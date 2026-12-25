package com.lectoria.app

import android.app.Activity
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.os.Bundle
import android.widget.*
import java.io.File
import kotlin.concurrent.thread

class MainActivity : Activity() {
    private var ia: LectorIA? = null
    private var imagen: Bitmap? = null
    private var ocupado = false
    private lateinit var salida: TextView
    private val modelo by lazy { File(filesDir, "modelo.litertlm") }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val l = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(40, 40, 40, 40) }
        fun boton(t: String, accion: () -> Unit) = l.addView(Button(this).apply { text = t; setOnClickListener { if (!ocupado) accion() } })
        boton("1. Cargar modelo (.litertlm)") { elegir("*/*", 1) }
        boton("2. Elegir imagen") { elegir("image/*", 2) }
        val pregunta = EditText(this).apply { hint = "Tu pregunta" }
        l.addView(pregunta)
        boton("Responder") { consultar(pregunta.text.toString().ifBlank { "¿Qué hay en la imagen?" }) }
        boton("Resumir") { consultar("Resume este documento.") }
        boton("¿Qué hay?") { consultar("Di qué hay en la imagen.") }
        salida = TextView(this).apply { textSize = 17f; setTextIsSelectable(true) }
        l.addView(salida)
        setContentView(ScrollView(this).apply { fitsSystemWindows = true; addView(l) })
    }

    private fun elegir(tipo: String, codigo: Int) =
        startActivityForResult(Intent(Intent.ACTION_GET_CONTENT).setType(tipo), codigo)

    private fun trabajar(aviso: String, tarea: () -> String) {
        ocupado = true
        salida.text = aviso
        thread {
            val r = try { tarea() } catch (e: Throwable) { "Error: ${e.message}" }
            runOnUiThread { salida.text = r; ocupado = false }
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        val uri = data?.data ?: return
        if (resultCode != RESULT_OK) return
        if (requestCode == 1) trabajar("Copiando el modelo, tarda varios minutos…") {
            ia?.close(); ia = null
            contentResolver.openInputStream(uri)!!.use { e -> modelo.outputStream().use { e.copyTo(it) } }
            "Modelo listo."
        } else try {
            imagen = ImageDecoder.decodeBitmap(ImageDecoder.createSource(contentResolver, uri)) { d, info, _ ->
                d.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                val lado = maxOf(info.size.width, info.size.height)
                if (lado > 1536) d.setTargetSize(info.size.width * 1536 / lado, info.size.height * 1536 / lado)
            }
            salida.text = "Imagen lista."
        } catch (e: Exception) { salida.text = "Error: ${e.message}" }
    }

    private fun consultar(q: String) {
        val img = imagen
        if (img == null || !modelo.exists()) { salida.text = "Primero carga el modelo y una imagen."; return }
        trabajar("Pensando…") {
            val lector = ia ?: LectorIA(applicationContext, modelo.absolutePath).also { ia = it }
            lector.preguntar(img, q)
        }
    }
}
