package com.example.kardex

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

// Datos del usuario que inició sesión
data class Usuario(val id: Int, val nombre: String)

// Una materia con su promedio (null si todavía no tiene notas)
data class Materia(val id: Int, val nombre: String, val promedio: Double?)

// Escala de calificación de la universidad (módulo 5 la modifica)
data class Escala(val minimo: Double, val maximo: Double, val aprobatoria: Double)

// Base de datos de la app. Todos los módulos usan esta misma clase.
class BaseDatos(context: Context) : SQLiteOpenHelper(context, "kardex.db", null, 1) {

    override fun onConfigure(db: SQLiteDatabase) {
        super.onConfigure(db)
        // Activa las llaves foráneas (necesario para el borrado en cascada)
        db.setForeignKeyConstraintsEnabled(true)
    }

    // Se ejecuta solo la primera vez, cuando la base todavía no existe
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE usuarios (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                nombre TEXT NOT NULL,
                usuario TEXT NOT NULL UNIQUE COLLATE NOCASE,
                password TEXT NOT NULL
            )
            """
        )
        db.execSQL(
            """
            CREATE TABLE materias (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                nombre TEXT NOT NULL,
                usuario_id INTEGER NOT NULL,
                FOREIGN KEY (usuario_id) REFERENCES usuarios(id) ON DELETE CASCADE
            )
            """
        )
        db.execSQL(
            """
            CREATE TABLE actividades (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                materia_id INTEGER NOT NULL,
                nombre TEXT NOT NULL,
                peso REAL NOT NULL,
                calificacion REAL NOT NULL,
                FOREIGN KEY (materia_id) REFERENCES materias(id) ON DELETE CASCADE
            )
            """
        )
        db.execSQL(
            """
            CREATE TABLE escala (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                minimo REAL NOT NULL,
                maximo REAL NOT NULL,
                aprobatoria REAL NOT NULL
            )
            """
        )
        // Escala inicial: de 0 a 100, se aprueba con 70
        db.execSQL("INSERT INTO escala (minimo, maximo, aprobatoria) VALUES (0, 100, 70)")
    }

    // Se ejecuta cuando se cambia el número de versión de la base
    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS actividades")
        db.execSQL("DROP TABLE IF EXISTS materias")
        db.execSQL("DROP TABLE IF EXISTS usuarios")
        db.execSQL("DROP TABLE IF EXISTS escala")
        onCreate(db)
    }

    // ---------- Usuarios ----------

    // Devuelve false si el nombre de usuario ya existe
    fun registrarUsuario(nombre: String, usuario: String, password: String): Boolean {
        val datos = ContentValues().apply {
            put("nombre", nombre)
            put("usuario", usuario)
            put("password", password)
        }
        val resultado = writableDatabase.insert("usuarios", null, datos)
        return resultado != -1L
    }

    // Devuelve el usuario si los datos son correctos, o null si no lo son
    fun iniciarSesion(usuario: String, password: String): Usuario? {
        val cursor = readableDatabase.rawQuery(
            "SELECT id, nombre FROM usuarios WHERE usuario = ? AND password = ?",
            arrayOf(usuario, password)
        )
        cursor.use {
            return if (it.moveToFirst()) Usuario(it.getInt(0), it.getString(1)) else null
        }
    }

    // ---------- Materias ----------

    // Materias del usuario con su promedio ponderado:
    // suma de (calificación x peso) / suma de los pesos
    fun obtenerMaterias(usuarioId: Int): List<Materia> {
        val lista = mutableListOf<Materia>()
        val cursor = readableDatabase.rawQuery(
            """
            SELECT m.id, m.nombre, SUM(a.calificacion * a.peso) / SUM(a.peso)
            FROM materias m
            LEFT JOIN actividades a ON a.materia_id = m.id
            WHERE m.usuario_id = ?
            GROUP BY m.id, m.nombre
            ORDER BY m.nombre COLLATE NOCASE
            """,
            arrayOf(usuarioId.toString())
        )
        cursor.use {
            while (it.moveToNext()) {
                val promedio = if (it.isNull(2)) null else it.getDouble(2)
                lista.add(Materia(it.getInt(0), it.getString(1), promedio))
            }
        }
        return lista
    }

    fun agregarMateria(nombre: String, usuarioId: Int) {
        val datos = ContentValues().apply {
            put("nombre", nombre)
            put("usuario_id", usuarioId)
        }
        writableDatabase.insert("materias", null, datos)
    }

    fun renombrarMateria(id: Int, nombre: String) {
        val datos = ContentValues().apply {
            put("nombre", nombre)
        }
        writableDatabase.update("materias", datos, "id = ?", arrayOf(id.toString()))
    }

    // Sus actividades se borran solas por el ON DELETE CASCADE
    fun eliminarMateria(id: Int) {
        writableDatabase.delete("materias", "id = ?", arrayOf(id.toString()))
    }


    // ---------- Escala (módulo 3 la lee) ----------

    // Escala de calificación guardada (por defecto 0 a 100, aprobatoria 70)
    fun obtenerEscala(): Escala {
        val cursor = readableDatabase.rawQuery(
            "SELECT minimo, maximo, aprobatoria FROM escala WHERE id = 1", null
        )
        cursor.use {
            return if (it.moveToFirst()) Escala(it.getDouble(0), it.getDouble(1), it.getDouble(2))
            else Escala(0.0, 100.0, 70.0)
        }
      
    }
    // ---------- Actividades (Módulo 2) ----------

    fun obtenerActividades(materiaId: Int): List<Actividad> {
        val lista = mutableListOf<Actividad>()
        val cursor = readableDatabase.rawQuery(
            "SELECT id, nombre, peso, calificacion FROM actividades WHERE materia_id = ? ORDER BY id",
            arrayOf(materiaId.toString())
        )
        cursor.use {
            while (it.moveToNext()) {
                lista.add(
                    Actividad(it.getInt(0), materiaId, it.getString(1), it.getDouble(2), it.getDouble(3))
                )
            }
        }
        return lista
    }

    fun agregarActividad(materiaId: Int, nombre: String, peso: Double, calificacion: Double) {
        val datos = ContentValues().apply {
            put("materia_id", materiaId)
            put("nombre", nombre)
            put("peso", peso)
            put("calificacion", calificacion)
        }
        writableDatabase.insert("actividades", null, datos)
    }

    fun eliminarActividad(id: Int) {
        writableDatabase.delete("actividades", "id = ?", arrayOf(id.toString()))
    }

    // ---------- Módulo 4: gráfica de progreso ----------

    // Escala de calificación actual (registro id = 1)
    fun obtenerEscalaParaGrafica(): EscalaGrafica {
        val cursor = readableDatabase.rawQuery(
            "SELECT maximo, aprobatoria FROM escala WHERE id = 1", null
        )
        cursor.use {
            return if (it.moveToFirst()) EscalaGrafica(it.getDouble(0), it.getDouble(1))
            else EscalaGrafica(100.0, 70.0)
        }
    }

    // Actividades de una materia como pares (nombre, calificación), en el orden en que se registraron
    fun obtenerActividadesParaGrafica(materiaId: Int): List<Pair<String, Double>> {
        val lista = mutableListOf<Pair<String, Double>>()
        val cursor = readableDatabase.rawQuery(
            "SELECT nombre, calificacion FROM actividades WHERE materia_id = ? ORDER BY id",
            arrayOf(materiaId.toString())
        )
        cursor.use {
            while (it.moveToNext()) {
                lista.add(Pair(it.getString(0), it.getDouble(1)))
            }
        }
        return lista
    }

    // ---------- Escala (Módulo 5) ----------

    // Cuántas calificaciones hay guardadas (para avisar antes de convertirlas)
    fun contarActividades(): Int {
        val cursor = readableDatabase.rawQuery("SELECT COUNT(*) FROM actividades", null)
        cursor.use {
            return if (it.moveToFirst()) it.getInt(0) else 0
        }
    }

    // Guarda la nueva escala y convierte de forma proporcional las calificaciones
    // que ya estaban registradas. Ej.: 85 en la escala 0-100 pasa a 8.5 en la escala 0-10.
    fun actualizarEscala(nueva: Escala) {
        val anterior = obtenerEscala()
        val db = writableDatabase
        db.beginTransaction()
        try {
            val rangoAnterior = anterior.maximo - anterior.minimo
            if (rangoAnterior > 0) {
                val factor = (nueva.maximo - nueva.minimo) / rangoAnterior
                db.execSQL(
                    "UPDATE actividades SET calificacion = ROUND(? + (calificacion - ?) * ?, 2)",
                    arrayOf<Any>(nueva.minimo, anterior.minimo, factor)
                )
            }

            val datos = ContentValues().apply {
                put("minimo", nueva.minimo)
                put("maximo", nueva.maximo)
                put("aprobatoria", nueva.aprobatoria)
            }
            val filas = db.update("escala", datos, "id = 1", null)
            if (filas == 0) {
                // Por si el registro de la escala no existe
                datos.put("id", 1)
                db.insert("escala", null, datos)
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }
}
