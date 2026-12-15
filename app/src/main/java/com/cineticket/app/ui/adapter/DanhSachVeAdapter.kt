package com.cineticket.app.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.cineticket.app.R
import com.cineticket.app.model.DonDatVe
import com.cineticket.app.ui.thanhphan.ThanhPhanGiaoDien
import com.cineticket.app.ui.theme.BangMauUngDung
import com.cineticket.app.tienich.TienIchDinhDang

/** `RecyclerView.Adapter` hiển thị danh sách Vé điện tử từ XML `item_ticket_card.xml`. */
class DanhSachVeAdapter(
    private val bookings: List<DonDatVe>,
    private val ui: ThanhPhanGiaoDien,
    private val onBookingClick: (DonDatVe) -> Unit
) : RecyclerView.Adapter<DanhSachVeAdapter.TicketViewHolder>() {

    class TicketViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val card: LinearLayout = itemView.findViewById(R.id.ticketItemCard)
        val movie: TextView = itemView.findViewById(R.id.tvTicketMovie)
        val status: TextView = itemView.findViewById(R.id.tvTicketStatus)
        val subtitle: TextView = itemView.findViewById(R.id.tvTicketSubtitle)
        val openBtn: TextView = itemView.findViewById(R.id.btnOpenTicket)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TicketViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_the_ve, parent, false)
        return TicketViewHolder(view)
    }

    override fun onBindViewHolder(holder: TicketViewHolder, position: Int) {
        val booking = bookings[position]
        holder.card.background = if (BangMauUngDung.isDarkMode) {
            ui.roundedBackground(BangMauUngDung.CardSurface, 16)
        } else {
            ui.borderedBackground(BangMauUngDung.BorderSubtle, BangMauUngDung.CardSurface, 16)
        }

        holder.movie.text = booking.movieTitle
        holder.movie.setTextColor(BangMauUngDung.TextPrimary)

        holder.status.text = if (booking.checkedIn) "ĐÃ XEM" else if (booking.isDuo) "CINE DUO" else "SẮP CHIẾU"
        holder.status.setTextColor(BangMauUngDung.GoldHighlight)
        holder.status.background = ui.roundedBackground(BangMauUngDung.ElevatedSurface, 8)

        holder.subtitle.text = "${booking.showDate} • ${booking.startTime} • ${booking.cinemaName}\n" +
                "Ghế ${booking.seats.joinToString(", ")} • ${TienIchDinhDang.formatCurrency(booking.totalAmount)}"
        holder.subtitle.setTextColor(BangMauUngDung.TextSecondary)

        holder.openBtn.background = ui.primaryGradientBackground(12)
        holder.openBtn.setOnClickListener { onBookingClick(booking) }
        holder.card.setOnClickListener { onBookingClick(booking) }
    }

    override fun getItemCount(): Int = bookings.size
}
