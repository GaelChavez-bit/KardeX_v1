# KardeX

Seguimiento de calificaciones. App Android en Kotlin, pantallas XML y base de datos SQLite.

## Módulos

| Módulo | Contenido | Estado |
|---|---|---|
| 1 | Login, registro y gestión de materias | Listo |
| 2 | Registro de notas y actividades | Pendiente |
| 3 | Cálculo del promedio global | Pendiente |
| 4 | Gráfica de progreso | Pendiente |
| 5 | Escala de calificación | Listo |

## Base de datos (`BaseDatos.kt`)

Todos usan esta clase. No creen otra base de datos.

| Tabla | Campos |
|---|---|
| `usuarios` | id, nombre, usuario, password |
| `materias` | id, nombre, usuario_id |
| `actividades` | id, materia_id, nombre, peso, calificacion |
| `escala` | id, minimo, maximo, aprobatoria |

- `escala` ya tiene un registro (`id = 1`): de 0 a 100, se aprueba con 70. El módulo 5 lo actualiza.
- Módulo 5 (`EscalaActivity`): el usuario elige una escala común (0-100, 0-10, 0-5, letras A-F) o una personalizada. `actualizarEscala(escala)` la guarda y **convierte proporcionalmente** las calificaciones ya registradas (85 en 0-100 pasa a 8.5 en 0-10).
- La escala de letras se guarda como 0 a 4 (A = 4, B = 3, C = 2, D = 1, F = 0). Para mostrar la letra usen `escala.esLetras()` y `escala.letra(valor)`.
- Al registrar una actividad, la calificación debe estar dentro de la escala.
- Promedio de una materia: suma de (calificación x peso) / suma de los pesos.
- `obtenerMaterias(usuarioId)` ya devuelve cada materia con su promedio (`null` si no tiene notas).
- Al eliminar una materia se borran sus actividades.
- Si cambian la estructura de una tabla, avisen al equipo y suban la versión de la base (se borran los datos).

## Cómo agregar su pantalla

1. Creen su `Activity` y su diseño XML. El diseño principal debe tener `android:id="@+id/main"` y en `onCreate` llamen a `ajustarMargenes()`.
2. Registren la `Activity` en `AndroidManifest.xml`.
3. Agreguen sus funciones de base de datos **al final** de la clase `BaseDatos`.
4. Ábranla desde `MainActivity`:
   - **Módulo 2:** en la función `abrirMateria`:
     ```kotlin
     val intent = Intent(this, ActividadesActivity::class.java)
     intent.putExtra("materia_id", materia.id)
     startActivity(intent)
     ```
   - **Módulos 3, 4 y 5:** agreguen un botón en `activity_main.xml` y envíen `usuarioId` con `intent.putExtra("usuario_id", usuarioId)`.

## Cómo trabajar con Git

1. Clonen el repositorio.
2. Creen una rama con su módulo, por ejemplo `modulo-2`. No trabajen directo en la rama principal.
3. Al terminar, hagan commit, push y un Pull Request.

Fecha límite para entregar los módulos: **1 de diciembre al mediodía**.
