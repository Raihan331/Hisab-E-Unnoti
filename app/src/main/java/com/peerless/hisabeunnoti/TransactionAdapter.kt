package com.peerless.hisabeunnoti

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class TransactionAdapter(
    private var items: List<Transaction>,
    private val onEdit: (Transaction) -> Unit,
    private val onDelete: (Transaction) -> Unit
) : RecyclerView.Adapter<TransactionAdapter.VH>() {

    class VH(v: View) : RecyclerView.ViewHolder(v) {
        val date: TextView = v.findViewById(R.id.tvTrxDate)
        val gave: TextView = v.findViewById(R.id.tvTrxGave)
        val got: TextView = v.findViewById(R.id.tvTrxGot)
        val note: TextView = v.findViewById(R.id.tvTrxNote)
        val btnEdit: ImageButton = v.findViewById(R.id.btnEditTrx)
        val btnDelete: ImageButton = v.findViewById(R.id.btnDeleteTrx)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_transaction, parent, false)
        return VH(v)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val t = items[position]
        holder.date.text = "${t.date}  ${t.time}"
        holder.gave.text = if (t.gave > 0) "-${String.format("%.0f", t.gave)}" else ""
        holder.got.text = if (t.got > 0) "+${String.format("%.0f", t.got)}" else ""
        holder.note.text = t.note
        holder.note.visibility = if (t.note.isBlank()) View.INVISIBLE else View.VISIBLE

        holder.btnEdit.setOnClickListener { onEdit(t) }
        holder.btnDelete.setOnClickListener { onDelete(t) }
    }

    override fun getItemCount() = items.size

    fun update(newList: List<Transaction>) {
        items = newList
        notifyDataSetChanged()
    }
}
