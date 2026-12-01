package com.example.kardex

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

// Muestra la lista de actividades de una materia
class ActividadAdapter(
    private val alEliminar: (Actividad) -> Unit
) : RecyclerView.Adapter<ActividadAdapter.Holder>() {

    private var lista = listOf<Actividad>()

    fun actualizar(nueva: List<Actividad>) {
        lista = nueva
        notifyDataSetChanged()
    }

    class Holder(vista: View) : RecyclerView.ViewHolder(vista) {
        val lblNombre: TextView = vista.findViewById(R.id.lblNombreActividad)
        val lblDetalle: TextView = vista.findViewById(R.id.lblDetalleActividad)
        val btnEliminar: Button = vista.findViewById(R.id.btnEliminarActividad)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val vista = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_actividad, parent, false)
        return Holder(vista)
    }

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val actividad = lista[position]
        holder.lblNombre.text = actividad.nombre
        holder.lblDetalle.text = "Peso: ${actividad.peso}%  |  Calificación: ${actividad.calificacion}"
        holder.btnEliminar.setOnClickListener { alEliminar(actividad) }
    }

    override fun getItemCount() = lista.size
}