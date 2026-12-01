package com.example.kardex

import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.Spinner
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity

class GraficaActivity : AppCompatActivity() {

    private lateinit var baseDatos: BaseDatos
    private lateinit var grafica: GraficaBarrasView
    private lateinit var lblTitulo: TextView
    private lateinit var lblResumen: TextView
    private lateinit var spMateria: Spinner

    private var usuarioId = 0
    private var materias: List<Materia> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_grafica)
        ajustarMargenes()

        baseDatos = BaseDatos(this)
        usuarioId = intent.getIntExtra("usuario_id", 0)

        grafica = findViewById(R.id.graficaBarras)
        lblTitulo = findViewById(R.id.lblTituloGrafica)
        lblResumen = findViewById(R.id.lblResumenGrafica)
        spMateria = findViewById(R.id.spMateria)

        findViewById<Button>(R.id.btnVolver).setOnClickListener { finish() }

        materias = baseDatos.obtenerMaterias(usuarioId)

        // La primera opción del selector es la vista general de todas las materias
        val opciones = listOf("Todas las materias") + materias.map { it.nombre }
        spMateria.adapter = ArrayAdapter(
            this, android.R.layout.simple_spinner_dropdown_item, opciones
        )
        spMateria.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(padre: AdapterView<*>?, vista: View?, posicion: Int, id: Long) {
                if (posicion == 0) mostrarPromedios() else mostrarActividades(materias[posicion - 1])
            }

            override fun onNothingSelected(padre: AdapterView<*>?) {}
        }
    }

    // Una barra por materia con su promedio (solo las que ya tienen notas)
    private fun mostrarPromedios() {
        val escala = baseDatos.obtenerEscalaParaGrafica()
        val datos = materias
            .filter { it.promedio != null }
            .map { DatoGrafica(it.nombre, it.promedio!!) }

        lblTitulo.text = "Promedio por materia"
        grafica.establecerDatos(datos, escala.maximo, escala.aprobatoria)
        lblResumen.text = if (datos.isEmpty()) {
            "Todavía no hay notas registradas."
        } else {
            val mejor = datos.maxByOrNull { it.valor }!!
            val peor = datos.minByOrNull { it.valor }!!
            "Mejor: ${mejor.etiqueta} (${"%.1f".format(mejor.valor)})\n" +
                "Más bajo: ${peor.etiqueta} (${"%.1f".format(peor.valor)})\n" +
                "Línea punteada: nota aprobatoria (${formato(escala.aprobatoria)})"
        }
    }

    // Una barra por actividad de la materia elegida
    private fun mostrarActividades(materia: Materia) {
        val escala = baseDatos.obtenerEscalaParaGrafica()
        val actividades = baseDatos.obtenerActividadesParaGrafica(materia.id)
        val datos = actividades.map { DatoGrafica(it.first, it.second) }

        lblTitulo.text = "Progreso en ${materia.nombre}"
        grafica.establecerDatos(datos, escala.maximo, escala.aprobatoria)
        lblResumen.text = if (datos.isEmpty()) {
            "Esta materia todavía no tiene actividades."
        } else {
            val promedio = materia.promedio
            "Actividades: ${datos.size}\n" +
                "Promedio de la materia: ${if (promedio == null) "—" else "%.2f".format(promedio)}\n" +
                "Línea punteada: nota aprobatoria (${formato(escala.aprobatoria)})"
        }
    }

    // Muestra 70 en lugar de 70.0
    private fun formato(n: Double): String =
        if (n % 1.0 == 0.0) n.toInt().toString() else n.toString()
}
