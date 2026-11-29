package com.example.kardex

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity

class RegistroActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_registro)
        ajustarMargenes()

        val baseDatos = BaseDatos(this)
        val txtNombre = findViewById<EditText>(R.id.txtNombre)
        val txtUsuario = findViewById<EditText>(R.id.txtUsuario)
        val txtPassword = findViewById<EditText>(R.id.txtPassword)
        val txtConfirmar = findViewById<EditText>(R.id.txtConfirmar)
        val btnRegistrar = findViewById<Button>(R.id.btnRegistrar)
        val btnVolver = findViewById<Button>(R.id.btnVolver)

        btnRegistrar.setOnClickListener {
            val nombre = txtNombre.text.toString().trim()
            val usuario = txtUsuario.text.toString().trim()
            val password = txtPassword.text.toString()
            val confirmar = txtConfirmar.text.toString()

            // Validaciones antes de guardar
            if (nombre.isEmpty() || usuario.isEmpty() || password.isEmpty() || confirmar.isEmpty()) {
                Toast.makeText(this, "Llena todos los campos", Toast.LENGTH_SHORT).show()
            } else if (password.length < 4) {
                Toast.makeText(this, "La contraseña debe tener al menos 4 caracteres", Toast.LENGTH_SHORT).show()
            } else if (password != confirmar) {
                Toast.makeText(this, "Las contraseñas no coinciden", Toast.LENGTH_SHORT).show()
            } else if (baseDatos.registrarUsuario(nombre, usuario, password)) {
                Toast.makeText(this, "Usuario registrado", Toast.LENGTH_SHORT).show()
                finish() // Regresa al login
            } else {
                Toast.makeText(this, "Ese nombre de usuario ya existe", Toast.LENGTH_SHORT).show()
            }
        }

        btnVolver.setOnClickListener {
            finish()
        }
    }
}
