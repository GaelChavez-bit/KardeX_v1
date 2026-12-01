package com.example.kardex

import android.content.Intent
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

// Pantalla principal: lista de materias del usuario
class MainActivity : AppCompatActivity() {

    private lateinit var baseDatos: BaseDatos
    private lateinit var adaptador: MateriaAdapter
    private lateinit var lblSinMaterias: TextView
    private var usuarioId = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ajustarMargenes()

        baseDatos = BaseDatos(this)
        usuarioId = intent.getIntExtra("usuario_id", 0)
        val nombre = intent.getStringExtra("nombre")
        findViewById<TextView>(R.id.lblBienvenida).text = "Bienvenido, $nombre"
        lblSinMaterias = findViewById(R.id.lblSinMaterias)

        adaptador = MateriaAdapter(
            alTocar = { materia -> abrirMateria(materia) },
            alRenombrar = { materia -> renombrar(materia) },
            alEliminar = { materia -> confirmarEliminar(materia) }
        )
        val lista = findViewById<RecyclerView>(R.id.listaMaterias)
        lista.layoutManager = LinearLayoutManager(this)
        lista.adapter = adaptador

        findViewById<Button>(R.id.btnAgregar).setOnClickListener {
            pedirNombre("Nueva materia", "") { nuevoNombre ->
                baseDatos.agregarMateria(nuevoNombre, usuarioId)
                cargarMaterias()
            }
        }

        // MÓDULO 3: promedio global
        findViewById<Button>(R.id.btnPromedio).setOnClickListener {
            val intent = Intent(this, PromedioActivity::class.java)
            intent.putExtra("usuario_id", usuarioId)
            startActivity(intent)
        }

        // MÓDULO 4: abre la gráfica de progreso
        findViewById<Button>(R.id.btnProgreso).setOnClickListener {
            val intent = Intent(this, GraficaActivity::class.java)
            intent.putExtra("usuario_id", usuarioId)
            startActivity(intent)
        }

        // MÓDULO 5: escala de calificación
        findViewById<Button>(R.id.btnEscala).setOnClickListener {
            val intent = Intent(this, EscalaActivity::class.java)
            intent.putExtra("usuario_id", usuarioId)
            startActivity(intent)
        }

        findViewById<Button>(R.id.btnCerrarSesion).setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }

    // Se ejecuta cada vez que se regresa a esta pantalla, así el promedio se actualiza
    override fun onResume() {
        super.onResume()
        cargarMaterias()
    }

    private fun cargarMaterias() {
        val materias = baseDatos.obtenerMaterias(usuarioId)
        adaptador.actualizar(materias)
        lblSinMaterias.visibility = if (materias.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun abrirMateria(materia: Materia) {
        val intent = Intent(this, ActividadesActivity::class.java)
        intent.putExtra("materia_id", materia.id)
        intent.putExtra("materia_nombre", materia.nombre)
        startActivity(intent)
    }

    private fun renombrar(materia: Materia) {
        pedirNombre("Renombrar materia", materia.nombre) { nuevoNombre ->
            baseDatos.renombrarMateria(materia.id, nuevoNombre)
            cargarMaterias()
        }
    }

    // Cuadro de diálogo para escribir el nombre de una materia
    private fun pedirNombre(titulo: String, nombreActual: String, alGuardar: (String) -> Unit) {
        val vista = layoutInflater.inflate(R.layout.dialog_materia, null)
        val txtNombre = vista.findViewById<EditText>(R.id.txtNombreMateria)
        txtNombre.setText(nombreActual)

        MaterialAlertDialogBuilder(this)
            .setTitle(titulo)
            .setView(vista)
            .setPositiveButton("Guardar") { _, _ ->
                val nombre = txtNombre.text.toString().trim()
                if (nombre.isEmpty()) {
                    Toast.makeText(this, "Escribe el nombre de la materia", Toast.LENGTH_SHORT).show()
                } else {
                    alGuardar(nombre)
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun confirmarEliminar(materia: Materia) {
        MaterialAlertDialogBuilder(this)
            .setTitle("Eliminar materia")
            .setMessage("¿Eliminar ${materia.nombre} y todas sus notas?")
            .setPositiveButton("Eliminar") { _, _ ->
                baseDatos.eliminarMateria(materia.id)
                cargarMaterias()
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }
}
