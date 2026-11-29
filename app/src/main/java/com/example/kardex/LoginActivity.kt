package com.example.kardex

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity

class LoginActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_login)
        ajustarMargenes()

        val baseDatos = BaseDatos(this)
        val txtUsuario = findViewById<EditText>(R.id.txtUsuario)
        val txtPassword = findViewById<EditText>(R.id.txtPassword)
        val btnEntrar = findViewById<Button>(R.id.btnEntrar)
        val btnIrRegistro = findViewById<Button>(R.id.btnIrRegistro)

        btnEntrar.setOnClickListener {
            val usuario = txtUsuario.text.toString().trim()
            val password = txtPassword.text.toString()

            if (usuario.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Llena todos los campos", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val encontrado = baseDatos.iniciarSesion(usuario, password)

            if (encontrado == null) {
                Toast.makeText(this, "Usuario o contraseña incorrectos", Toast.LENGTH_SHORT).show()
            } else {
                // Abre la pantalla principal y le envía los datos del usuario
                val intent = Intent(this, MainActivity::class.java)
                intent.putExtra("usuario_id", encontrado.id)
                intent.putExtra("nombre", encontrado.nombre)
                startActivity(intent)
                finish()
            }
        }

        btnIrRegistro.setOnClickListener {
            startActivity(Intent(this, RegistroActivity::class.java))
        }
    }
}
