package com.auramusic.app.utils

import com.google.android.gms.tasks.Task
import com.google.mlkit.common.model.DownloadConditions
import com.google.mlkit.nl.languageid.LanguageIdentification
import com.google.mlkit.nl.translate.TranslateLanguage
import com.google.mlkit.nl.translate.Translation
import com.google.mlkit.nl.translate.Translator
import com.google.mlkit.nl.translate.TranslatorOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.util.concurrent.ConcurrentHashMap
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * Traduce letras al español en el propio teléfono con ML Kit: el texto no sale del dispositivo.
 * El modelo de cada idioma (unos 30 MB) se descarga una sola vez y después funciona sin conexión.
 */
object LyricsTranslator {

    sealed interface Result {
        /** Una traducción por línea, en el mismo orden; vacía donde la línea no tiene texto. */
        data class Translated(val lines: List<String>, val sourceLanguage: String) : Result
        /** La letra ya está en español: no hace falta traducir. */
        data object AlreadySpanish : Result
        data class Failed(val reason: String) : Result
    }

    private const val TARGET = TranslateLanguage.SPANISH
    private val cache = ConcurrentHashMap<String, Result>()
    private val translators = ConcurrentHashMap<String, Translator>()
    private val mutex = Mutex()

    suspend fun translate(cacheKey: String, lines: List<String>): Result {
        cache[cacheKey]?.let { return it }
        return mutex.withLock {
            cache[cacheKey] ?: translateUncached(lines).also { result ->
                // Los fallos no se guardan: pueden deberse a no tener conexión para bajar el modelo
                if (result !is Result.Failed) cache[cacheKey] = result
            }
        }
    }

    private suspend fun translateUncached(lines: List<String>): Result = withContext(Dispatchers.IO) {
        val sample = lines.filter { it.isNotBlank() }.joinToString("\n").take(1500)
        if (sample.isBlank()) return@withContext Result.Failed("La letra está vacía")

        val detected = try {
            LanguageIdentification.getClient().identifyLanguage(sample).await()
        } catch (e: Exception) {
            return@withContext Result.Failed("No se pudo detectar el idioma")
        }
        val source = when (detected) {
            "und" -> TranslateLanguage.ENGLISH
            else -> TranslateLanguage.fromLanguageTag(detected)
                ?: return@withContext Result.Failed("Este idioma no se puede traducir todavía")
        }
        if (source == TARGET) return@withContext Result.AlreadySpanish

        val translator = translators.getOrPut(source) {
            Translation.getClient(
                TranslatorOptions.Builder()
                    .setSourceLanguage(source)
                    .setTargetLanguage(TARGET)
                    .build()
            )
        }
        try {
            translator.downloadModelIfNeeded(DownloadConditions.Builder().build()).await()
        } catch (e: Exception) {
            return@withContext Result.Failed("Necesitas conexión la primera vez para descargar el traductor")
        }

        // Las letras repiten mucho el estribillo: cada línea distinta se traduce una sola vez
        val translatedByLine = HashMap<String, String>()
        try {
            for (line in lines.map { it.trim() }.filter { it.isNotEmpty() }.distinct()) {
                translatedByLine[line] = translator.translate(line).await()
            }
        } catch (e: Exception) {
            return@withContext Result.Failed("No se pudo traducir la letra")
        }
        Result.Translated(
            lines = lines.map { translatedByLine[it.trim()].orEmpty() },
            sourceLanguage = source
        )
    }

    private suspend fun <T> Task<T>.await(): T = suspendCancellableCoroutine { cont ->
        addOnSuccessListener { cont.resume(it) }
        addOnFailureListener { cont.resumeWithException(it) }
        addOnCanceledListener { cont.cancel() }
    }
}
