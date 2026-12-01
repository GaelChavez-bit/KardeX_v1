package com.example.kardex

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View
import java.util.Locale

// Un dato de la gráfica: el texto de abajo y el valor de la barra
data class DatoGrafica(val etiqueta: String, val valor: Double)

// Valor máximo de la escala y nota con la que se aprueba
data class EscalaGrafica(val maximo: Double, val aprobatoria: Double)

// Gráfica de barras sencilla dibujada con Canvas (sin librerías externas)
class GraficaBarrasView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    private var datos: List<DatoGrafica> = emptyList()
    private var valorMaximo = 100.0
    private var aprobatoria = 70.0

    private val densidad = resources.displayMetrics.density
    private val pincelBarra = Paint(Paint.ANTI_ALIAS_FLAG)
    private val pincelEje = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.GRAY
        strokeWidth = 2f * densidad
    }
    private val pincelLinea = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#F9A825")
        strokeWidth = 2f * densidad
        style = Paint.Style.STROKE
        pathEffect = android.graphics.DashPathEffect(floatArrayOf(16f, 12f), 0f)
    }
    private val pincelTexto = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.DKGRAY
        textAlign = Paint.Align.CENTER
        textSize = 12f * densidad
    }

    private val verde = Color.parseColor("#2E7D32")
    private val rojo = Color.parseColor("#C62828")

    // Cambia los datos y vuelve a dibujar
    fun establecerDatos(nuevos: List<DatoGrafica>, maximo: Double, notaAprobatoria: Double) {
        datos = nuevos
        valorMaximo = if (maximo <= 0) 100.0 else maximo
        aprobatoria = notaAprobatoria
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        if (datos.isEmpty()) {
            canvas.drawText("Sin datos para mostrar", width / 2f, height / 2f, pincelTexto)
            return
        }

        val margenIzq = 16f * densidad
        val margenDer = 16f * densidad
        val margenSup = 24f * densidad
        val margenInf = 32f * densidad

        val areaAncho = width - margenIzq - margenDer
        val areaAlto = height - margenSup - margenInf
        val base = margenSup + areaAlto

        // Eje horizontal
        canvas.drawLine(margenIzq, base, width - margenDer, base, pincelEje)

        // Cada dato ocupa el mismo espacio; la barra usa el 60 % de ese espacio
        val espacio = areaAncho / datos.size
        val anchoBarra = espacio * 0.6f

        datos.forEachIndexed { i, dato ->
            val proporcion = (dato.valor / valorMaximo).coerceIn(0.0, 1.0).toFloat()
            val alto = areaAlto * proporcion
            val izq = margenIzq + espacio * i + (espacio - anchoBarra) / 2
            val barra = RectF(izq, base - alto, izq + anchoBarra, base)

            pincelBarra.color = if (dato.valor >= aprobatoria) verde else rojo
            canvas.drawRoundRect(barra, 6f * densidad, 6f * densidad, pincelBarra)

            // Valor arriba de la barra
            canvas.drawText(
                String.format(Locale.US, "%.1f", dato.valor),
                barra.centerX(), barra.top - 6f * densidad, pincelTexto
            )

            // Etiqueta abajo, recortada para que quepa en su espacio
            canvas.drawText(
                recortar(dato.etiqueta, espacio),
                barra.centerX(), base + 18f * densidad, pincelTexto
            )
        }

        // Línea punteada de la nota aprobatoria
        val proporcionAprob = (aprobatoria / valorMaximo).coerceIn(0.0, 1.0).toFloat()
        val yAprob = base - areaAlto * proporcionAprob
        canvas.drawLine(margenIzq, yAprob, width - margenDer, yAprob, pincelLinea)
    }

    // Recorta el texto con "…" si es más ancho que el espacio disponible
    private fun recortar(texto: String, anchoMaximo: Float): String {
        if (pincelTexto.measureText(texto) <= anchoMaximo) return texto
        var corto = texto
        while (corto.length > 1 && pincelTexto.measureText("$corto…") > anchoMaximo) {
            corto = corto.dropLast(1)
        }
        return "$corto…"
    }
}
