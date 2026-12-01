package com.example.kardex

import android.graphics.Color
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import com.google.android.material.dialog.MaterialAlertDialogBuilder

// MÓDULO 5: configuración de la escala de calificación de la universidad.
// La escala se guarda en la tabla "escala" (id = 1) y la usan los módulos 2 y 3.
class EscalaActivity : AppCompatActivity() {

    private lateinit var baseDatos: BaseDatos
    private lateinit var txtMinimo: EditText
    private lateinit var txtMaximo: EditText
    private lateinit var txtAprobatoria: EditText
    private lateinit var lblVistaPrevia: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_escala)
        ajustarMargenes()

        baseDatos = BaseDatos(this)
        txtMinimo = findViewById(R.id.txtMinimo)
        txtMaximo = findViewById(R.id.txtMaximo)
        txtAprobatoria = findViewById(R.id.txtAprobatoria)
        lblVistaPrevia = findViewById(R.id.lblVistaPrevia)

        val actual = baseDatos.obtenerEscala()
        findViewById<TextView>(R.id.lblEscalaActual).text = "Escala actual: ${describir(actual)}"
        llenarCampos(actual)

        // Escalas comunes: llenan los campos con un toque
        findViewById<Button>(R.id.btnEscala100).setOnClickListener {
            llenarCampos(Escala(0.0, 100.0, 70.0))
        }
        findViewById<Button>(R.id.btnEscala10).setOnClickListener {
            llenarCampos(Escala(0.0, 10.0, 7.0))
        }
        findViewById<Button>(R.id.btnEscala5).setOnClickListener {
            llenarCampos(Escala(0.0, 5.0, 3.0))
        }
        findViewById<Button>(R.id.btnEscalaLetras).setOnClickListener {
            llenarCampos(Escala(0.0, 4.0, 1.0)) // A = 4 ... F = 0, se aprueba con D
        }

        // La vista previa se actualiza mientras se escribe
        txtMinimo.doAfterTextChanged { actualizarVistaPrevia() }
        txtMaximo.doAfterTextChanged { actualizarVistaPrevia() }
        txtAprobatoria.doAfterTextChanged { actualizarVistaPrevia() }
        actualizarVistaPrevia()

        findViewById<Button>(R.id.btnGuardarEscala).setOnClickListener { guardar() }
        findViewById<Button>(R.id.btnCancelarEscala).setOnClickListener { finish() }
    }

    private fun llenarCampos(escala: Escala) {
        txtMinimo.setText(formatoEscala(escala.minimo))
        txtMaximo.setText(formatoEscala(escala.maximo))
        txtAprobatoria.setText(formatoEscala(escala.aprobatoria))
    }

    // Lee los tres campos; devuelve null si alguno está vacío o no es un número
    private fun leerCampos(): Escala? {
        val minimo = numero(txtMinimo)
        val maximo = numero(txtMaximo)
        val aprobatoria = numero(txtAprobatoria)
        if (minimo == null || maximo == null || aprobatoria == null) return null
        return Escala(minimo, maximo, aprobatoria)
    }

    private fun numero(campo: EditText): Double? =
        campo.text.toString().trim().replace(',', '.').toDoubleOrNull()

    // Devuelve el mensaje de error, o null si la escala es válida
    private fun validar(escala: Escala?): String? = when {
        escala == null -> "Llena los tres campos con números"
        escala.maximo <= escala.minimo -> "El máximo debe ser mayor que el mínimo"
        escala.aprobatoria < escala.minimo || escala.aprobatoria > escala.maximo ->
            "La calificación aprobatoria debe estar entre el mínimo y el máximo"
        else -> null
    }

    private fun actualizarVistaPrevia() {
        val escala = leerCampos()
        val error = validar(escala)
        if (error != null || escala == null) {
            lblVistaPrevia.text = error ?: ""
            lblVistaPrevia.setTextColor(Color.parseColor("#C62828"))
        } else {
            var texto = "Las calificaciones irán ${describir(escala)}."
            if (escala.esLetras()) {
                texto += "\nEquivalencias: A = 4, B = 3, C = 2, D = 1, F = 0"
            }
            lblVistaPrevia.text = texto
            lblVistaPrevia.setTextColor(Color.parseColor("#2E7D32"))
        }
    }

    private fun guardar() {
        val nueva = leerCampos()
        val error = validar(nueva)
        if (error != null || nueva == null) {
            Toast.makeText(this, error ?: "Revisa los datos", Toast.LENGTH_SHORT).show()
            return
        }

        val actual = baseDatos.obtenerEscala()
        if (nueva == actual) {
            Toast.makeText(this, "No hubo cambios", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        // Si cambia el rango y ya hay notas, se avisa que se van a convertir
        val total = baseDatos.contarActividades()
        val cambiaRango = nueva.minimo != actual.minimo || nueva.maximo != actual.maximo
        if (total > 0 && cambiaRango) {
            val ejemplo = convertir(actual.aprobatoria, actual, nueva)
            MaterialAlertDialogBuilder(this)
                .setTitle("Cambiar escala")
                .setMessage(
                    "Hay $total calificaciones registradas en la escala de " +
                            "${formatoEscala(actual.minimo)} a ${formatoEscala(actual.maximo)}. " +
                            "Se convertirán a la nueva escala (por ejemplo, " +
                            "${formatoEscala(actual.aprobatoria)} pasará a ${formatoEscala(ejemplo)})."
                )
                .setPositiveButton("Cambiar") { _, _ -> aplicar(nueva) }
                .setNegativeButton("Cancelar", null)
                .show()
        } else {
            aplicar(nueva)
        }
    }

    private fun aplicar(nueva: Escala) {
        baseDatos.actualizarEscala(nueva)
        Toast.makeText(this, "Escala guardada", Toast.LENGTH_SHORT).show()
        finish()
    }

    // Misma conversión que hace BaseDatos.actualizarEscala()
    private fun convertir(valor: Double, de: Escala, a: Escala): Double {
        val rango = de.maximo - de.minimo
        if (rango <= 0) return valor
        val resultado = a.minimo + (valor - de.minimo) * (a.maximo - a.minimo) / rango
        return Math.round(resultado * 100) / 100.0
    }
}

// ---------- Funciones de apoyo de la escala (las pueden usar otros módulos) ----------

// La escala de 0 a 4 equivale a letras: A = 4, B = 3, C = 2, D = 1, F = 0
fun Escala.esLetras(): Boolean = minimo == 0.0 && maximo == 4.0

// Letra que corresponde a una calificación de la escala de 0 a 4
fun Escala.letra(valor: Double): String = when {
    valor >= 3.5 -> "A"
    valor >= 2.5 -> "B"
    valor >= 1.5 -> "C"
    valor >= 0.5 -> "D"
    else -> "F"
}

// Texto como "de 0 a 100, se aprueba con 70"
fun describir(escala: Escala): String {
    var texto = "de ${formatoEscala(escala.minimo)} a ${formatoEscala(escala.maximo)}, " +
            "se aprueba con ${formatoEscala(escala.aprobatoria)}"
    if (escala.esLetras()) {
        texto += " (letras A a F, se aprueba con ${escala.letra(escala.aprobatoria)})"
    }
    return texto
}

// 70.0 se muestra como "70" y 8.5 como "8.5"
fun formatoEscala(n: Double): String =
    if (n == Math.floor(n)) n.toLong().toString()
    else (Math.round(n * 100) / 100.0).toString()
