package com.lumetime.app.ui

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.RecyclerView
import com.lumetime.app.R
import com.lumetime.app.model.CountdownItem
import com.lumetime.app.model.CountdownMode

/**
 * Modular swipe-gesture controller for LumeTime countdown cards:
 * Swipe Left = Delete + Undo, Swipe Right = Pin or Daily Habit Check-In.
 */
object MainSwipeController {

    fun attach(
        context: Context,
        recyclerView: RecyclerView,
        adapter: CountdownAdapter,
        onSwipeDelete: (CountdownItem) -> Unit,
        onSwipeRightAction: (CountdownItem) -> Unit
    ) {
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        val swipeRect = RectF()
        val corner = ThemeManager.dp(context, 22f)
        val iconSize = ThemeManager.dp(context, 22f).toInt()
        val iconInset = ThemeManager.dp(context, 20f).toInt()
        val bottomMargin = ThemeManager.dp(context, 12f)

        val callback = object : ItemTouchHelper.SimpleCallback(
            0,
            ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT
        ) {
            override fun onMove(
                rv: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ): Boolean = false

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val pos = viewHolder.bindingAdapterPosition
                val item = adapter.currentList.getOrNull(pos) ?: return
                ThemeManager.performTapHaptic(viewHolder.itemView)
                if (direction == ItemTouchHelper.LEFT) {
                    onSwipeDelete(item)
                } else {
                    onSwipeRightAction(item)
                }
            }

            override fun onChildDraw(
                c: Canvas,
                rv: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                dX: Float,
                dY: Float,
                actionState: Int,
                isCurrentlyActive: Boolean
            ) {
                val itemView = viewHolder.itemView
                val palette = ThemeManager.getPalette(context)
                val pos = viewHolder.bindingAdapterPosition
                val item = adapter.currentList.getOrNull(pos)

                if (dX < -8f) {
                    bgPaint.color = ThemeManager.withAlpha(palette.urgentCoral, 0x38)
                    swipeRect.set(
                        itemView.left.toFloat(),
                        itemView.top.toFloat(),
                        itemView.right.toFloat(),
                        (itemView.bottom.toFloat() - bottomMargin).coerceAtLeast(itemView.top.toFloat())
                    )
                    c.drawRoundRect(swipeRect, corner, corner, bgPaint)

                    ContextCompat.getDrawable(context, R.drawable.ic_delete)?.let { icon ->
                        val cy = ((swipeRect.top + swipeRect.bottom) * 0.5f).toInt()
                        val right = itemView.right - iconInset
                        icon.setTint(palette.urgentCoral)
                        icon.setBounds(right - iconSize, cy - iconSize / 2, right, cy + iconSize / 2)
                        icon.draw(c)
                    }
                } else if (dX > 8f) {
                    val accent = item?.let {
                        runCatching { Color.parseColor(it.accentHex) }.getOrDefault(palette.accent)
                    } ?: palette.accent
                    bgPaint.color = ThemeManager.withAlpha(accent, 0x38)
                    swipeRect.set(
                        itemView.left.toFloat(),
                        itemView.top.toFloat(),
                        itemView.right.toFloat(),
                        (itemView.bottom.toFloat() - bottomMargin).coerceAtLeast(itemView.top.toFloat())
                    )
                    c.drawRoundRect(swipeRect, corner, corner, bgPaint)

                    val resId = if (item?.mode == CountdownMode.COUNT_UP) {
                        R.drawable.ic_check
                    } else {
                        R.drawable.ic_pin
                    }
                    ContextCompat.getDrawable(context, resId)?.let { icon ->
                        val cy = ((swipeRect.top + swipeRect.bottom) * 0.5f).toInt()
                        val left = itemView.left + iconInset
                        icon.setTint(accent)
                        icon.setBounds(left, cy - iconSize / 2, left + iconSize, cy + iconSize / 2)
                        icon.draw(c)
                    }
                }
                super.onChildDraw(c, rv, viewHolder, dX, dY, actionState, isCurrentlyActive)
            }
        }
        ItemTouchHelper(callback).attachToRecyclerView(recyclerView)
    }
}
