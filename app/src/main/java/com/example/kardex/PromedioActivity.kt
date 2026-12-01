package com.example.kardex

import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.progressindicator.LinearProgressIndicator

// MÓDULO 3: promedio global (GPA) calculado con las notas de todas las materias
class PromedioActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_promedio)
        ajustarMargenes()

        findViewById<android.widget.Button>(R.id.btnVolver).setOnClickListener { finish() }

        val usuarioId = intent.getIntExtra("usuario_id", 0)
        val baseDatos = BaseDatos(this)
        val materias = baseDatos.obtenerMaterias(usuarioId)
        val escala = baseDatos.obtenerEscala()

        val lblPromedio = findViewById<TextView>(R.id.lblPromedioGlobal)
        val lblEstado = findViewById<TextView>(R.id.lblEstado)
        val lblEscala = findViewById<TextView>(R.id.lblEscala)
        val lblResumen = findViewById<TextView>(R.id.lblResumen)
        val barra = findViewById<LinearProgressIndicator>(R.id.barraPromedio)
        val contenedor = findViewById<LinearLayout>(R.id.contenedorMaterias)

        lblEscala.text = "Escala: ${formato(escala.minimo)} a ${formato(escala.maximo)}" +
                "  ·  Aprobatoria: ${formato(escala.aprobatoria)}"

        // Solo cuentan las materias que ya tienen notas
        val conNotas = materias.mapNotNull { it.promedio }

        if (conNotas.isEmpty()) {
            lblPromedio.text = "--"
            lblEstado.text = "Aún no hay calificaciones"
            lblResumen.text = "Agrega actividades a tus materias para ver tu promedio."
            barra.progress = 0
        } else {
            val global = conNotas.average()
            val aprobado = global >= escala.aprobatoria
            val rango = escala.maximo - escala.minimo

            lblPromedio.text = String.format("%.2f", global) +
                    if (escala.esLetras()) " ${escala.letra(global)}" else "" // Módulo 5
            lblEstado.text = if (aprobado) "Aprobando ✔" else "Por debajo de la aprobatoria ✘"
            lblEstado.setTextColor(Color.parseColor(if (aprobado) "#2E7D32" else "#C62828"))
            lblResumen.text = "Calculado con ${conNotas.size} de ${materias.size} materias"

            val porcentaje = if (rango > 0) ((global - escala.minimo) / rango * 100) else 0.0
            barra.setProgressCompat(porcentaje.coerceIn(0.0, 100.0).toInt(), true)
        }

        // Una fila por materia: nombre a la izquierda, promedio a la derecha
        for (materia in materias) {
            val fila = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                setPadding(0, 12, 0, 12)
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                )
            }
            val nombre = TextView(this).apply {
                text = materia.nombre
                textSize = 16f
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            }
            val valor = TextView(this).apply {
                textSize = 16f
                gravity = Gravity.END
                val p = materia.promedio
                if (p == null) {
                    text = "Sin notas"
                } else {
                    text = String.format("%.2f", p) +
                            if (escala.esLetras()) " (${escala.letra(p)})" else "" // Módulo 5
                    setTextColor(Color.parseColor(if (p >= escala.aprobatoria) "#2E7D32" else "#C62828"))
                }
            }
            fila.addView(nombre)
            fila.addView(valor)
            contenedor.addView(fila)
        }
    }

    // 70.0 se muestra como "70" y 8.5 como "8.5"
    private fun formato(n: Double): String =
        if (n == n.toLong().toDouble()) n.toLong().toString() else n.toString()
}
