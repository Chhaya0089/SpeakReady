package com.example.mlkit

import com.example.models.HandwritingCandidate
import com.example.models.LanguageCatalog
import com.example.models.ModelDownloadState
import com.google.android.gms.tasks.Task
import com.google.mlkit.common.model.DownloadConditions
import com.google.mlkit.common.model.RemoteModelManager
import com.google.mlkit.nl.languageid.LanguageIdentification
import com.google.mlkit.nl.languageid.LanguageIdentificationOptions
import com.google.mlkit.nl.translate.TranslateLanguage
import com.google.mlkit.nl.translate.TranslateRemoteModel
import com.google.mlkit.nl.translate.Translation
import com.google.mlkit.nl.translate.TranslatorOptions
import com.google.mlkit.vision.digitalink.recognition.DigitalInkRecognition
import com.google.mlkit.vision.digitalink.recognition.DigitalInkRecognitionModel
import com.google.mlkit.vision.digitalink.recognition.DigitalInkRecognitionModelIdentifier
import com.google.mlkit.vision.digitalink.recognition.DigitalInkRecognizerOptions
import com.google.mlkit.vision.digitalink.recognition.Ink
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

data class InkPointSample(
    val x: Float,
    val y: Float,
    val timestampMs: Long
)

data class TranslationOutput(
    val translatedText: String,
    val sourceCode: String,
    val targetCode: String
)

data class LanguageIdOutput(
    val languageTag: String,
    val displayName: String,
    val isUncertain: Boolean
)

private suspend fun <T> Task<T>.awaitResult(): T = suspendCancellableCoroutine { cont ->
    addOnSuccessListener { result ->
        if (cont.isActive) cont.resume(result)
    }
    addOnFailureListener { err ->
        if (cont.isActive) cont.resumeWithException(err)
    }
    addOnCanceledListener {
        if (cont.isActive) cont.cancel()
    }
}

object MlKitLanguagePackManager {

    fun buildCatalogInventory(downloadedKeys: Set<String> = emptySet()): List<ModelDownloadState> {
        val seenTranslation = mutableSetOf<String>()
        val seenInk = mutableSetOf<String>()
        val items = mutableListOf<ModelDownloadState>()

        LanguageCatalog.languages.forEach { lang ->
            val tCode = lang.mlKitTranslateCode
            if (tCode != null && seenTranslation.add(tCode)) {
                val key = "translate:$tCode"
                items += ModelDownloadState(
                    modelKey = key,
                    displayName = "${lang.displayName.substringBefore(" (")} Offline Translation",
                    modelType = "TRANSLATION",
                    bcp47Tag = tCode,
                    isDownloaded = key in downloadedKeys,
                    sizeMbHint = 30
                )
            }
            val inkTag = lang.mlKitInkLanguageTag
            if (inkTag != null && seenInk.add(inkTag)) {
                val key = "ink:$inkTag"
                items += ModelDownloadState(
                    modelKey = key,
                    displayName = "${lang.displayName.substringBefore(" (")} Handwriting Ink",
                    modelType = "DIGITAL_INK",
                    bcp47Tag = inkTag,
                    isDownloaded = key in downloadedKeys,
                    sizeMbHint = 20
                )
            }
        }
        return items
    }

    suspend fun checkTranslationDownloaded(mlKitTranslateCode: String): Boolean {
        return try {
            val lang = TranslateLanguage.fromLanguageTag(mlKitTranslateCode) ?: return false
            val model = TranslateRemoteModel.Builder(lang).build()
            RemoteModelManager.getInstance().isModelDownloaded(model).awaitResult()
        } catch (_: Throwable) {
            false
        }
    }

    suspend fun checkInkDownloaded(inkTag: String): Boolean {
        return try {
            val id = DigitalInkRecognitionModelIdentifier.fromLanguageTag(inkTag) ?: return false
            val model = DigitalInkRecognitionModel.builder(id).build()
            RemoteModelManager.getInstance().isModelDownloaded(model).awaitResult()
        } catch (_: Throwable) {
            false
        }
    }

    suspend fun downloadTranslationModel(mlKitTranslateCode: String, requireWifi: Boolean): Result<Unit> {
        return try {
            val lang = TranslateLanguage.fromLanguageTag(mlKitTranslateCode)
                ?: return Result.failure(IllegalArgumentException("Unsupported ML Kit translation code: $mlKitTranslateCode"))
            val model = TranslateRemoteModel.Builder(lang).build()
            val conditionsBuilder = DownloadConditions.Builder()
            if (requireWifi) conditionsBuilder.requireWifi()
            RemoteModelManager.getInstance().download(model, conditionsBuilder.build()).awaitResult()
            Result.success(Unit)
        } catch (t: Throwable) {
            Result.failure(Exception(t.localizedMessage ?: "Could not download translation model."))
        }
    }

    suspend fun deleteTranslationModel(mlKitTranslateCode: String): Result<Unit> {
        return try {
            val lang = TranslateLanguage.fromLanguageTag(mlKitTranslateCode)
                ?: return Result.failure(IllegalArgumentException("Unsupported ML Kit translation code: $mlKitTranslateCode"))
            val model = TranslateRemoteModel.Builder(lang).build()
            RemoteModelManager.getInstance().deleteDownloadedModel(model).awaitResult()
            Result.success(Unit)
        } catch (t: Throwable) {
            Result.failure(Exception(t.localizedMessage ?: "Could not delete translation model."))
        }
    }

    suspend fun downloadInkModel(inkTag: String, requireWifi: Boolean): Result<Unit> {
        return try {
            val id = DigitalInkRecognitionModelIdentifier.fromLanguageTag(inkTag)
                ?: return Result.failure(IllegalArgumentException("Unsupported ML Kit handwriting script: $inkTag"))
            val model = DigitalInkRecognitionModel.builder(id).build()
            val conditionsBuilder = DownloadConditions.Builder()
            if (requireWifi) conditionsBuilder.requireWifi()
            RemoteModelManager.getInstance().download(model, conditionsBuilder.build()).awaitResult()
            Result.success(Unit)
        } catch (t: Throwable) {
            Result.failure(Exception(t.localizedMessage ?: "Could not download handwriting model."))
        }
    }

    suspend fun deleteInkModel(inkTag: String): Result<Unit> {
        return try {
            val id = DigitalInkRecognitionModelIdentifier.fromLanguageTag(inkTag)
                ?: return Result.failure(IllegalArgumentException("Unsupported ML Kit handwriting script: $inkTag"))
            val model = DigitalInkRecognitionModel.builder(id).build()
            RemoteModelManager.getInstance().deleteDownloadedModel(model).awaitResult()
            Result.success(Unit)
        } catch (t: Throwable) {
            Result.failure(Exception(t.localizedMessage ?: "Could not delete handwriting model."))
        }
    }
}

object MlKitTranslationHelper {
    suspend fun translateIfDownloaded(
        text: String,
        sourceCode: String,
        targetCode: String
    ): Result<TranslationOutput> {
        val clean = text.trim()
        if (clean.isBlank()) {
            return Result.failure(IllegalArgumentException("Enter text to translate first."))
        }
        val src = TranslateLanguage.fromLanguageTag(sourceCode)
            ?: return Result.failure(IllegalArgumentException("Unsupported source language ($sourceCode)."))
        val tgt = TranslateLanguage.fromLanguageTag(targetCode)
            ?: return Result.failure(IllegalArgumentException("Unsupported target language ($targetCode)."))

        if (src == tgt) {
            return Result.success(TranslationOutput(clean, src, tgt))
        }

        return try {
            val srcDownloaded = MlKitLanguagePackManager.checkTranslationDownloaded(src)
            val tgtDownloaded = MlKitLanguagePackManager.checkTranslationDownloaded(tgt)
            if (!srcDownloaded || !tgtDownloaded) {
                val missing = buildList {
                    if (!srcDownloaded) add(LanguageCatalog.byBaseCode(src).displayName)
                    if (!tgtDownloaded) add(LanguageCatalog.byBaseCode(tgt).displayName)
                }
                return Result.failure(
                    IllegalStateException("Offline translation model needed for: ${missing.joinToString(", ")}. Download it in Language Packs.")
                )
            }
            val client = Translation.getClient(
                TranslatorOptions.Builder()
                    .setSourceLanguage(src)
                    .setTargetLanguage(tgt)
                    .build()
            )
            try {
                val translated = client.translate(clean).awaitResult()
                Result.success(TranslationOutput(translated, src, tgt))
            } finally {
                client.close()
            }
        } catch (t: Throwable) {
            Result.failure(Exception(t.localizedMessage ?: "Offline translation failed on this device."))
        }
    }
}

object MlKitLanguageIdHelper {
    suspend fun identifyLanguage(text: String): Result<LanguageIdOutput> {
        val clean = text.trim()
        if (clean.length < 2) {
            return Result.failure(IllegalArgumentException("Enter at least a few characters to detect the language."))
        }
        return try {
            val identifier = LanguageIdentification.getClient(
                LanguageIdentificationOptions.Builder()
                    .setConfidenceThreshold(0.5f)
                    .build()
            )
            try {
                val tag = identifier.identifyLanguage(clean).awaitResult()
                if (tag == "und" || tag.isBlank()) {
                    Result.success(
                        LanguageIdOutput(
                            languageTag = "und",
                            displayName = "Uncertain / mixed script",
                            isUncertain = true
                        )
                    )
                } else {
                    val matched = LanguageCatalog.byBaseCode(tag)
                    val label = if (matched.baseLanguageCode.equals(tag, true)) {
                        matched.displayName
                    } else {
                        tag.uppercase()
                    }
                    Result.success(
                        LanguageIdOutput(
                            languageTag = tag,
                            displayName = label,
                            isUncertain = false
                        )
                    )
                }
            } finally {
                identifier.close()
            }
        } catch (t: Throwable) {
            Result.failure(Exception(t.localizedMessage ?: "On-device language identification is unavailable in this environment."))
        }
    }
}

object MlKitDigitalInkHelper {
    suspend fun recognizeInk(
        strokes: List<List<InkPointSample>>,
        inkLanguageTag: String
    ): Result<List<HandwritingCandidate>> {
        val nonEmptyStrokes = strokes.filter { it.isNotEmpty() }
        if (nonEmptyStrokes.isEmpty()) {
            return Result.failure(IllegalArgumentException("Draw a character or word on the pad first."))
        }
        return try {
            val identifier = DigitalInkRecognitionModelIdentifier.fromLanguageTag(inkLanguageTag)
                ?: return Result.failure(IllegalArgumentException("Unsupported script tag: $inkLanguageTag"))
            val downloaded = MlKitLanguagePackManager.checkInkDownloaded(inkLanguageTag)
            if (!downloaded) {
                return Result.failure(
                    IllegalStateException("Handwriting recognition model for '$inkLanguageTag' is not downloaded yet. Tap Download Model first.")
                )
            }
            val model = DigitalInkRecognitionModel.builder(identifier).build()
            val recognizer = DigitalInkRecognition.getClient(
                DigitalInkRecognizerOptions.builder(model).build()
            )
            try {
                val inkBuilder = Ink.builder()
                nonEmptyStrokes.forEach { strokePoints ->
                    val strokeBuilder = Ink.Stroke.builder()
                    strokePoints.forEach { pt ->
                        strokeBuilder.addPoint(Ink.Point.create(pt.x, pt.y, pt.timestampMs))
                    }
                    inkBuilder.addStroke(strokeBuilder.build())
                }
                val result = recognizer.recognize(inkBuilder.build()).awaitResult()
                val candidates = result.candidates.take(5).map {
                    HandwritingCandidate(text = it.text, score = it.score)
                }
                Result.success(candidates)
            } finally {
                recognizer.close()
            }
        } catch (t: Throwable) {
            Result.failure(Exception(t.localizedMessage ?: "Handwriting recognition failed on this device."))
        }
    }
}
