package com.example.kardex

import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

// Evita que la pantalla quede debajo de la barra de estado, los botones o el teclado.
// La vista principal de cada diseño debe tener el id "main".
fun AppCompatActivity.ajustarMargenes() {
    ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { vista, insets ->
        val margen = insets.getInsets(
            WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime()
        )
        vista.setPadding(margen.left, margen.top, margen.right, margen.bottom)
        insets
    }
}
