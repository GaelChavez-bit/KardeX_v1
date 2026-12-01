package com.example.kardex

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.dialog.MaterialAlertDialogBuilder

// Módulo 2: registro de notas y actividades de una materia
class ActividadesActivity : AppCompatActivity() {

    private lateinit var baseDatos: BaseDatos
    private lateinit var adaptador: ActividadAdapter
    private lateinit var lblResumen: TextView
    private lateinit var lblSinActividades: TextView
    private var actividades = listOf<Actividad>()
    private var materiaId = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_actividades)
        ajustarMargenes()

        findViewById<android.widget.Button>(R.id.btnVolver).setOnClickListener { finish() }

        baseDatos = BaseDatos(this)
        // Módulo 5: la calificación debe estar dentro de la escala configurada
        val escala = baseDatos.obtenerEscala()
        materiaId = intent.getIntExtra("materia_id", 0)
        val nombreMateria = intent.getStringExtra("materia_nombre") ?: "Actividades"
        findViewById<TextView>(R.id.lblTituloMateria).text = nombreMateria
        lblResumen = findViewById(R.id.lblResumen)
        lblSinActividades = findViewById(R.id.lblSinActividades)

        val txtNombre = findViewById<EditText>(R.id.txtNombreActividad)
        val txtPeso = findViewById<EditText>(R.id.txtPeso)
        val txtCalificacion = findViewById<EditText>(R.id.txtCalificacion)
        txtCalificacion.hint = "Calificación (de ${formatoEscala(escala.minimo)} a ${formatoEscala(escala.maximo)})"

        adaptador = ActividadAdapter { actividad -> confirmarEliminar(actividad) }
        val lista = findViewById<RecyclerView>(R.id.listaActividades)
        lista.layoutManager = LinearLayoutManager(this)
        lista.adapter = adaptador

        findViewById<Button>(R.id.btnAgregarActividad).setOnClickListener {
            val nombre = txtNombre.text.toString().trim()
            val peso = txtPeso.text.toString().replace(',', '.').toDoubleOrNull()
            val calificacion = txtCalificacion.text.toString().replace(',', '.').toDoubleOrNull()

            if (nombre.isEmpty() || peso == null || calificacion == null) {
                Toast.makeText(this, "Llena todos los campos", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (peso <= 0) {
                Toast.makeText(this, "El peso debe ser mayor que 0", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (calificacion < escala.minimo || calificacion > escala.maximo) {
                Toast.makeText(
                    this,
                    "La calificación debe estar entre ${formatoEscala(escala.minimo)} y ${formatoEscala(escala.maximo)}",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }
            if (actividades.sumOf { it.peso } + peso > 100) {
                Toast.makeText(this, "El peso total no puede pasar de 100%", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            baseDatos.agregarActividad(materiaId, nombre, peso, calificacion)
            txtNombre.text.clear()
            txtPeso.text.clear()
            txtCalificacion.text.clear()
            cargarActividades()
        }

        cargarActividades()
    }

    private fun cargarActividades() {
        actividades = baseDatos.obtenerActividades(materiaId)
        adaptador.actualizar(actividades)
        lblSinActividades.visibility = if (actividades.isEmpty()) View.VISIBLE else View.GONE

        // Mismo cálculo que usa la base: suma de (calificación x peso) / suma de pesos
        val pesoTotal = actividades.sumOf { it.peso }
        val promedio = if (pesoTotal > 0) {
            actividades.sumOf { it.calificacion * it.peso } / pesoTotal
        } else 0.0
        lblResumen.text = "Peso total: $pesoTotal% de 100%  |  Promedio: ${"%.2f".format(promedio)}"
    }

    private fun confirmarEliminar(actividad: Actividad) {
        MaterialAlertDialogBuilder(this)
            .setTitle("Eliminar actividad")
            .setMessage("¿Eliminar ${actividad.nombre}?")
            .setPositiveButton("Eliminar") { _, _ ->
                baseDatos.eliminarActividad(actividad.id)
                cargarActividades()
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }
}