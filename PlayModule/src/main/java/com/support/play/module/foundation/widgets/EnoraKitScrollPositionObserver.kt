package com.support.play.module.foundation.widgets

import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.SnapHelper

internal class EnoraKitScrollPositionObserver(
    private val snapHelper: SnapHelper,
    private val behavior: Behavior,
    cl: OnSnapPositionChangeListener?
) : RecyclerView.OnScrollListener() {
    internal enum class Behavior {
        NOTIFY_ON_SCROLL,
        NOTIFY_ON_SCROLL_STATE_IDLE
    }

    internal interface OnSnapPositionChangeListener {
        fun onSnapPositionChange(position: Int)
    }

    var snapPosition = RecyclerView.NO_POSITION
    private var listener: OnSnapPositionChangeListener? = null

    init {
        listener = cl
    }

    private fun getSnapPosition(sh: SnapHelper?, recyclerView: RecyclerView): Int {
        val layoutManager = recyclerView.layoutManager ?: return RecyclerView.NO_POSITION
        val snapView = snapHelper.findSnapView(layoutManager) ?: return RecyclerView.NO_POSITION
        return layoutManager.getPosition(snapView)
    }

    override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
        super.onScrolled(recyclerView, dx, dy)
        if (behavior == Behavior.NOTIFY_ON_SCROLL) {
            maybeNotifySnapPositionChange(recyclerView)
        }
    }

    override fun onScrollStateChanged(recyclerView: RecyclerView, newState: Int) {
        super.onScrollStateChanged(recyclerView, newState)
        if (behavior == Behavior.NOTIFY_ON_SCROLL_STATE_IDLE
            && newState == RecyclerView.SCROLL_STATE_IDLE
        ) {
            maybeNotifySnapPositionChange(recyclerView)
        }
    }

    private fun maybeNotifySnapPositionChange(recyclerView: RecyclerView) {
        val curPosition = getSnapPosition(snapHelper, recyclerView)
        if (curPosition != snapPosition) {
            if (listener != null) {
                listener?.onSnapPositionChange(curPosition)
            }
            snapPosition = curPosition
        }
    }
}