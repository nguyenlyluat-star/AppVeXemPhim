package com.cineticket.app.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.cineticket.app.R
import com.cineticket.app.model.GiaoDich
import com.cineticket.app.ui.thanhphan.ThanhPhanGiaoDien
import com.cineticket.app.ui.theme.BangMauUngDung
import com.cineticket.app.tienich.TienIchDinhDang

/** `RecyclerView.Adapter` hiển thị Lịch sử giao dịch từ XML `item_transaction_card.xml`. */
class LichSuGiaoDichAdapter(
    private val transactions: List<GiaoDich>,
    private val ui: ThanhPhanGiaoDien
) : RecyclerView.Adapter<LichSuGiaoDichAdapter.TransactionViewHolder>() {

    class TransactionViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val card: LinearLayout = itemView.findViewById(R.id.transactionItemCard)
        val movie: TextView = itemView.findViewById(R.id.tvTxMovie)
        val meta: TextView = itemView.findViewById(R.id.tvTxMeta)
        val status: TextView = itemView.findViewById(R.id.tvTxStatus)
        val amount: TextView = itemView.findViewById(R.id.tvTxAmount)
        val code: TextView = itemView.findViewById(R.id.tvTxCode)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TransactionViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_giao_dich, parent, false)
        return TransactionViewHolder(view)
    }

    override fun onBindViewHolder(holder: TransactionViewHolder, position: Int) {
        val tx = transactions[position]
        holder.card.background = if (BangMauUngDung.isDarkMode) {
            ui.roundedBackground(BangMauUngDung.CardSurface, 16)
        } else {
            ui.borderedBackground(BangMauUngDung.BorderSubtle, BangMauUngDung.CardSurface, 16)
        }

        holder.movie.text = tx.movieTitle
        holder.movie.setTextColor(BangMauUngDung.TextPrimary)

        holder.meta.text = "${tx.paymentMethod} • ${TienIchDinhDang.formatDateTime(tx.createdAt)}"
        holder.meta.setTextColor(BangMauUngDung.TextSecondary)

        holder.status.text = tx.status
        holder.status.setTextColor(BangMauUngDung.TextSecondary)

        holder.amount.text = TienIchDinhDang.formatCurrency(tx.amount)
        holder.amount.setTextColor(BangMauUngDung.TextPrimary)

        holder.code.text = tx.bookingCode
        holder.code.setTextColor(BangMauUngDung.GoldHighlight)
    }

    override fun getItemCount(): Int = transactions.size
}
