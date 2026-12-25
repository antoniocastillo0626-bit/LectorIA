package com.lectoria.app

import android.content.Context
import android.graphics.Bitmap
import com.google.ai.edge.litertlm.*
import java.io.ByteArrayOutputStream

/** Imagen + pregunta -> respuesta, dentro del teléfono. Llamar fuera del hilo principal. */
class LectorIA(context: Context, rutaModelo: String) : AutoCloseable {
    private val motor = Engine(EngineConfig(modelPath = rutaModelo, backend = Backend.CPU(),
        visionBackend = Backend.CPU(), cacheDir = context.cacheDir.absolutePath)).also { it.initialize() }

    private val instrucciones = "Lees documentos en imágenes. Responde en español. Usa solo lo que se ve. " +
        "No inventes. Copia nombres, números y fechas exactamente. Si algo no se lee, dilo."

    fun preguntar(imagen: Bitmap, pregunta: String): String {
        val png = ByteArrayOutputStream().also { imagen.compress(Bitmap.CompressFormat.PNG, 100, it) }.toByteArray()
        return motor.createConversation(ConversationConfig(systemInstruction = Contents.of(instrucciones))).use {
            it.sendMessage(Contents.of(Content.ImageBytes(png), Content.Text(pregunta))).toString()
        }
    }

    override fun close() = motor.close()
}
