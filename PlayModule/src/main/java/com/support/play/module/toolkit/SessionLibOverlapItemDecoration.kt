package com.support.play.module.toolkit

import android.content.Context
import android.graphics.Rect
import android.view.View
import androidx.recyclerview.widget.RecyclerView

internal class SessionLibOverlapItemDecoration(val context: Context, val overlapDp: Int) :
    RecyclerView.ItemDecoration() {

    private val overlapPx: Int =
        (context.resources.displayMetrics.density * overlapDp.toFloat()).toInt()

    override fun getItemOffsets(
        outRect: Rect, view: View, parent: RecyclerView, state: RecyclerView.State
    ) {
        if (parent.getChildAdapterPosition(view) == 0) return
        else if (parent.getChildAdapterPosition(view) == 1) outRect.set(
            -(context.resources.displayMetrics.density * 3.toFloat()).toInt(),
            0,
            0,
            0
        )
        else outRect.set(-overlapDp, 0, 0, 0)
    }
}