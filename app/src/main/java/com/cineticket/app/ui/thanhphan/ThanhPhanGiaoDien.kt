package com.cineticket.app.ui.thanhphan

import android.app.AlertDialog
import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.widget.CheckBox
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.cineticket.app.ui.theme.BangMauUngDung
import com.cineticket.app.tienich.TienIchHeThong

/**
 * Bộ công cụ dựng các thành phần giao diện tái sử dụng (Design System Kit),
 * hỗ trợ tự động thích ứng Chế độ Tối / Sáng (`AppTheme`) và nhúng `RecyclerView` chuẩn Android.
 */
class ThanhPhanGiaoDien(private val context: Context) {

    fun dp(value: Int): Int = (value * context.resources.displayMetrics.density).toInt()

    fun roundedBackground(color: Int = BangMauUngDung.CardSurface, radiusDp: Int = 16): GradientDrawable =
        GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radiusDp).toFloat()
        }

    fun primaryGradientBackground(radiusDp: Int = 12): GradientDrawable =
        GradientDrawable(
            GradientDrawable.Orientation.LEFT_RIGHT,
            intArrayOf(BangMauUngDung.AccentGradientStart, BangMauUngDung.AccentGradientEnd)
        ).apply {
            cornerRadius = dp(radiusDp).toFloat()
        }

    fun borderedBackground(
        strokeColor: Int,
        fillColor: Int = BangMauUngDung.CardSurface,
        radiusDp: Int = 15
    ): GradientDrawable = roundedBackground(fillColor, radiusDp).apply {
        setStroke(dp(1), strokeColor)
    }

    fun linearLayout(horizontal: Boolean = false): LinearLayout = LinearLayout(context).apply {
        orientation = if (horizontal) LinearLayout.HORIZONTAL else LinearLayout.VERTICAL
    }

    fun textView(
        text: String,
        sizeSp: Float = 15f,
        color: Int = BangMauUngDung.TextPrimary,
        bold: Boolean = false
    ): TextView = TextView(context).apply {
        this.text = text
        textSize = sizeSp
        setTextColor(color)
        if (bold) setTypeface(null, Typeface.BOLD)
        setLineSpacing(dp(3).toFloat(), 1f)
    }

    fun addViewWithMargin(parent: LinearLayout, view: View, bottomMarginDp: Int = 9) {
        val existing = view.layoutParams
        val width = existing?.width ?: LinearLayout.LayoutParams.MATCH_PARENT
        val height = existing?.height ?: LinearLayout.LayoutParams.WRAP_CONTENT
        parent.addView(
            view,
            LinearLayout.LayoutParams(width, height).apply {
                bottomMargin = dp(bottomMarginDp)
            }
        )
    }

    fun addScreenHeader(parent: LinearLayout, heading: String, caption: String = "") {
        addViewWithMargin(parent, textView(heading, 25f, BangMauUngDung.TextPrimary, bold = true), 8)
        if (caption.isNotEmpty()) {
            addViewWithMargin(parent, textView(caption, 13f, BangMauUngDung.TextSecondary), 19)
        }
    }

    fun addCard(parent: LinearLayout, contentBlock: (LinearLayout) -> Unit): LinearLayout {
        val card = linearLayout().apply {
            background = if (BangMauUngDung.isDarkMode) {
                roundedBackground(BangMauUngDung.CardSurface, 16)
            } else {
                borderedBackground(BangMauUngDung.BorderSubtle, BangMauUngDung.CardSurface, 16)
            }
            setPadding(dp(16), dp(16), dp(16), dp(16))
        }
        addViewWithMargin(parent, card, 12)
        contentBlock(card)
        return card
    }

    fun addInfoRow(parent: LinearLayout, label: String, value: String) {
        val row = linearLayout(horizontal = true).apply { gravity = Gravity.CENTER_VERTICAL }
        row.addView(
            textView(label, 14f, BangMauUngDung.TextSecondary),
            LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        )
        row.addView(textView(value, 14f, BangMauUngDung.TextPrimary, bold = true))
        addViewWithMargin(parent, row, 9)
    }

    fun addButton(
        parent: LinearLayout,
        label: String,
        primary: Boolean = true,
        onClick: () -> Unit
    ): TextView {
        val buttonView = TextView(context).apply {
            text = label
            textSize = 15f
            setTextColor(if (primary) Color.WHITE else BangMauUngDung.TextPrimary)
            gravity = Gravity.CENTER
            setTypeface(null, Typeface.BOLD)
            background = if (primary) {
                primaryGradientBackground(12)
            } else {
                roundedBackground(BangMauUngDung.ElevatedSurface, 13)
            }
            setPadding(dp(12), dp(14), dp(12), dp(14))
            setOnClickListener { onClick() }
        }
        addViewWithMargin(parent, buttonView, 9)
        return buttonView
    }

    fun addChipRow(
        parent: LinearLayout,
        options: List<String>,
        selectedOption: String,
        onSelect: (String) -> Unit
    ) {
        val row = linearLayout(horizontal = true).apply { gravity = Gravity.CENTER_VERTICAL }
        options.forEach { option ->
            val isSelected = option == selectedOption
            val chip = textView(
                text = option,
                sizeSp = 12f,
                color = if (isSelected) Color.WHITE else BangMauUngDung.TextSecondary,
                bold = isSelected
            ).apply {
                gravity = Gravity.CENTER
                background = roundedBackground(
                    if (isSelected) BangMauUngDung.AccentRed else BangMauUngDung.ElevatedSurface,
                    11
                )
                setPadding(dp(8), dp(11), dp(8), dp(11))
                setOnClickListener { onSelect(option) }
            }
            row.addView(
                chip,
                LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
                    marginEnd = dp(5)
                }
            )
        }
        addViewWithMargin(parent, row, 18)
    }

    fun addTextInput(
        parent: LinearLayout,
        hint: String,
        initialValue: String = "",
        isPassword: Boolean = false
    ): EditText {
        val input = EditText(context).apply {
            setSingleLine(true)
            textSize = 15f
            setTextColor(BangMauUngDung.TextPrimary)
            setHintTextColor(BangMauUngDung.TextSecondary)
            setText(initialValue)
            setHint(hint)
            background = roundedBackground(BangMauUngDung.ElevatedSurface, 11)
            setPadding(dp(14), dp(13), dp(14), dp(13))
            if (isPassword) {
                inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
            }
        }
        addViewWithMargin(parent, input, 13)
        return input
    }

    fun addCheckBox(
        parent: LinearLayout,
        label: String,
        checked: Boolean = false,
        textColor: Int = BangMauUngDung.TextSecondary
    ): CheckBox {
        val checkBox = CheckBox(context).apply {
            text = label
            setTextColor(textColor)
            isChecked = checked
            buttonTintList = ColorStateList.valueOf(BangMauUngDung.GoldHighlight)
        }
        addViewWithMargin(parent, checkBox, 9)
        return checkBox
    }

    fun addSectionBlock(
        parent: LinearLayout,
        heading: String,
        description: String,
        onClick: () -> Unit
    ) {
        val card = linearLayout().apply {
            background = if (BangMauUngDung.isDarkMode) {
                roundedBackground(BangMauUngDung.CardSurface, 17)
            } else {
                borderedBackground(BangMauUngDung.BorderSubtle, BangMauUngDung.CardSurface, 17)
            }
            setPadding(dp(16), dp(16), dp(16), dp(16))
            setOnClickListener { onClick() }
        }
        addViewWithMargin(card, textView(heading, 16f, BangMauUngDung.TextPrimary, bold = true), 5)
        addViewWithMargin(card, textView(description, 12f, BangMauUngDung.TextSecondary), 0)
        addViewWithMargin(parent, card, 15)
    }

    fun addMovieCard(
        parent: LinearLayout,
        movieTitle: String,
        subtitle: String,
        onActionClick: () -> Unit
    ) {
        addCard(parent) { card ->
            addViewWithMargin(card, textView("🎞  $movieTitle", 19f, BangMauUngDung.TextPrimary, bold = true), 8)
            addViewWithMargin(card, textView(subtitle, 13f, BangMauUngDung.TextSecondary), 12)
            addButton(card, "Xem chi tiết  ›", primary = true, onClick = onActionClick)
        }
    }

    /** Nhúng `RecyclerView` chuẩn Android vào màn hình với `LinearLayoutManager`. */
    fun addRecyclerView(parent: LinearLayout, adapter: RecyclerView.Adapter<*>): RecyclerView {
        val rv = RecyclerView(context).apply {
            layoutManager = LinearLayoutManager(context)
            isNestedScrollingEnabled = false
            this.adapter = adapter
        }
        addViewWithMargin(parent, rv, 12)
        return rv
    }

    fun showConfirmDialog(
        title: String,
        message: String,
        confirmText: String,
        onConfirm: () -> Unit
    ) {
        AlertDialog.Builder(context)
            .setTitle(title)
            .setMessage(message)
            .setNegativeButton("Đóng", null)
            .setPositiveButton(confirmText) { _, _ -> onConfirm() }
            .show()
    }

    fun showToast(message: String) {
        TienIchHeThong.showToast(context, message)
    }
}
