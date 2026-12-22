package com.peerless.hisabeunnoti

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView

class AccountAdapter(
    private var items: List<Account>,
    private val onClick: (Account) -> Unit
) : RecyclerView.Adapter<AccountAdapter.VH>() {

    class VH(v: View) : RecyclerView.ViewHolder(v) {
        val card: CardView = v.findViewById(R.id.cardAccount)
        val name: TextView = v.findViewById(R.id.tvAccName)
        val phone: TextView = v.findViewById(R.id.tvAccPhone)
        val balance: TextView = v.findViewById(R.id.tvAccBalance)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_account, parent, false)
        return VH(v)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val acc = items[position]
        val ctx = holder.itemView.context
        val pausedSuffix = if (acc.isPaused) " ${ctx.getString(R.string.paused_label)}" else ""
        holder.name.text = acc.name + pausedSuffix
        holder.phone.text = acc.phone
        holder.card.setCardBackgroundColor(
            ContextCompat.getColor(ctx, if (acc.isPaused) R.color.paused_bg else R.color.card_bg)
        )
        if (acc.due > 0) {
            holder.balance.text = "-${String.format("%.0f", acc.due)}"
            holder.balance.setTextColor(ContextCompat.getColor(ctx, R.color.red_due))
        } else {
            holder.balance.text = "+${String.format("%.0f", acc.totalGot)}"
            holder.balance.setTextColor(ContextCompat.getColor(ctx, R.color.green_received))
        }
        holder.itemView.setOnClickListener { onClick(acc) }
    }

    override fun getItemCount() = items.size

    fun update(newList: List<Account>) {
        items = newList
        notifyDataSetChanged()
    }
}
