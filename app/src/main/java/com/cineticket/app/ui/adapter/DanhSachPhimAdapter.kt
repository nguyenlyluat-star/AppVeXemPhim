package com.cineticket.app.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.cineticket.app.R
import com.cineticket.app.model.Phim
import com.cineticket.app.ui.thanhphan.ThanhPhanGiaoDien
import com.cineticket.app.ui.theme.BangMauUngDung
import java.util.Locale

/** `RecyclerView.Adapter` chuẩn Android hiển thị danh sách phim sử dụng XML `item_movie_card.xml`. */
class DanhSachPhimAdapter(
    private val movies: List<Phim>,
    private val ui: ThanhPhanGiaoDien,
    private val onMovieClick: (Phim) -> Unit
) : RecyclerView.Adapter<DanhSachPhimAdapter.MovieViewHolder>() {

    class MovieViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val card: LinearLayout = itemView.findViewById(R.id.movieItemCard)
        val title: TextView = itemView.findViewById(R.id.tvMovieTitle)
        val meta: TextView = itemView.findViewById(R.id.tvMovieMeta)
        val actionBtn: TextView = itemView.findViewById(R.id.btnMovieDetail)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MovieViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_the_phim, parent, false)
        return MovieViewHolder(view)
    }

    override fun onBindViewHolder(holder: MovieViewHolder, position: Int) {
        val movie = movies[position]
        holder.card.background = if (BangMauUngDung.isDarkMode) {
            ui.roundedBackground(BangMauUngDung.CardSurface, 16)
        } else {
            ui.borderedBackground(BangMauUngDung.BorderSubtle, BangMauUngDung.CardSurface, 16)
        }
        holder.title.text = movie.title
        holder.title.setTextColor(BangMauUngDung.TextPrimary)

        val statusTag = if (movie.status == Phim.STATUS_COMING_SOON) "Sắp chiếu" else "Đang chiếu"
        holder.meta.text = "★ ${"%.1f".format(Locale.US, movie.rating)} • ${movie.genre} • ${movie.ageRating} • $statusTag"
        holder.meta.setTextColor(BangMauUngDung.TextSecondary)

        holder.actionBtn.background = ui.primaryGradientBackground(12)
        holder.actionBtn.setOnClickListener { onMovieClick(movie) }
        holder.card.setOnClickListener { onMovieClick(movie) }
    }

    override fun getItemCount(): Int = movies.size
}
