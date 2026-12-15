package com.cineticket.app.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.cineticket.app.R
import com.cineticket.app.model.ThongBao
import com.cineticket.app.ui.thanhphan.ThanhPhanGiaoDien
import com.cineticket.app.ui.theme.BangMauUngDung

/** `RecyclerView.Adapter` hiển thị Thông báo người dùng từ XML `item_notification_card.xml`. */
class DanhSachThongBaoAdapter(
    private val items: List<ThongBao>,
    private val ui: ThanhPhanGiaoDien,
    private val onItemClick: (ThongBao) -> Unit
) : RecyclerView.Adapter<DanhSachThongBaoAdapter.NotificationViewHolder>() {

    class NotificationViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val card: LinearLayout = itemView.findViewById(R.id.notificationItemCard)
        val title: TextView = itemView.findViewById(R.id.tvNotiTitle)
        val message: TextView = itemView.findViewById(R.id.tvNotiMessage)
        val actionBtn: TextView = itemView.findViewById(R.id.btnNotiAction)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NotificationViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_thong_bao, parent, false)
        return NotificationViewHolder(view)
    }

    override fun onBindViewHolder(holder: NotificationViewHolder, position: Int) {
        val item = items[position]
        holder.card.background = if (BangMauUngDung.isDarkMode) {
            ui.roundedBackground(BangMauUngDung.CardSurface, 16)
        } else {
            ui.borderedBackground(BangMauUngDung.BorderSubtle, BangMauUngDung.CardSurface, 16)
        }

        holder.title.text = item.title
        holder.title.setTextColor(BangMauUngDung.TextPrimary)

        holder.message.text = item.message
        holder.message.setTextColor(BangMauUngDung.TextSecondary)

        holder.actionBtn.background = ui.roundedBackground(BangMauUngDung.ElevatedSurface, 11)
        holder.actionBtn.setTextColor(BangMauUngDung.TextPrimary)
        holder.actionBtn.setOnClickListener { onItemClick(item) }
    }

    override fun getItemCount(): Int = items.size
}
