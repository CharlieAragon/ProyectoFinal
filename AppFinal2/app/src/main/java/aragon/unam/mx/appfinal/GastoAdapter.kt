package aragon.unam.mx.appfinal

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class GastoAdapter(
    private val listaGastos: List<Gasto>,
    private val onBorrarClick: (Gasto) -> Unit
) : RecyclerView.Adapter<GastoAdapter.GastoViewHolder>() {

    class GastoViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvConcepto: TextView = view.findViewById(R.id.tvConceptoItem)
        val tvMonto: TextView = view.findViewById(R.id.tvMontoItem)
        val btnBorrar: ImageButton = view.findViewById(R.id.btnBorrar)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GastoViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_gasto, parent, false)
        return GastoViewHolder(view)
    }

    override fun onBindViewHolder(holder: GastoViewHolder, position: Int) {
        val gasto = listaGastos[position]
        holder.tvConcepto.text = gasto.concepto
        holder.tvMonto.text = "$ ${gasto.monto}"
        holder.btnBorrar.setOnClickListener {
            onBorrarClick(gasto)
        }
    }
    override fun getItemCount() = listaGastos.size
}