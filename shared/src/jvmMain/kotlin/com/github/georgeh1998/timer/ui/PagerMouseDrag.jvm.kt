package com.github.georgeh1998.timer.ui

import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.pager.PagerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

private const val FLING_VELOCITY = 200f

@Composable
internal actual fun Modifier.pagerMouseDrag(pagerState: PagerState): Modifier {
    val draggableState = rememberDraggableState { delta ->
        // ドラッグ方向とスクロール方向は逆(左へドラッグ=次ページへ進む)
        pagerState.dispatchRawDelta(-delta)
    }
    return draggable(
        state = draggableState,
        orientation = Orientation.Horizontal,
        onDragStopped = { velocity ->
            // currentPage はスナップ位置に最も近いページなので、
            // 弱いドラッグはそこへ戻し、速いフリックは隣のページへ送る
            val target = when {
                velocity < -FLING_VELOCITY -> pagerState.currentPage + 1
                velocity > FLING_VELOCITY -> pagerState.currentPage - 1
                else -> pagerState.currentPage
            }.coerceIn(0, pagerState.pageCount - 1)
            pagerState.animateScrollToPage(target)
        },
    )
}
