package com.example.kardex

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.util.Locale

// Conecta la lista de materias con el RecyclerView
class MateriaAdapter(
    private val alTocar: (Materia) -> Unit,
    private val alRenombrar: (Materia) -> Unit,
    private val alEliminar: (Materia) -> Unit
) : RecyclerView.Adapter<MateriaAdapter.MateriaViewHolder>() {

    private var materias: List<Materia> = emptyList()

    // Guarda las vistas de una fila
    class MateriaViewHolder(vista: View) : RecyclerView.ViewHolder(vista) {
        val lblNombre: TextView = vista.findViewById(R.id.lblNombreMateria)
        val lblPromedio: TextView = vista.findViewById(R.id.lblPromedio)
        val btnRenombrar: Button = vista.findViewById(R.id.btnRenombrar)
        val btnEliminar: Button = vista.findViewById(R.id.btnEliminar)
    }

    // Cambia los datos y vuelve a dibujar la lista
    fun actualizar(nuevas: List<Materia>) {
        materias = nuevas
        notifyDataSetChanged()
    }

    // Crea una fila a partir de item_materia.xml
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MateriaViewHolder {
        val vista = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_materia, parent, false)
        return MateriaViewHolder(vista)
    }

    // Llena una fila con los datos de una materia
    override fun onBindViewHolder(holder: MateriaViewHolder, position: Int) {
        val materia = materias[position]
        holder.lblNombre.text = materia.nombre
        holder.lblPromedio.text = if (materia.promedio == null) {
            "Sin notas"
        } else {
            String.format(Locale.US, "Promedio: %.2f", materia.promedio)
        }
        holder.itemView.setOnClickListener { alTocar(materia) }
        holder.btnRenombrar.setOnClickListener { alRenombrar(materia) }
        holder.btnEliminar.setOnClickListener { alEliminar(materia) }
    }

    override fun getItemCount(): Int = materias.size
}
