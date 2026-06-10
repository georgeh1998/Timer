package com.github.georgeh1998.timer.ui

import androidx.compose.foundation.pager.PagerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * デスクトップではマウスのボタンドラッグが scrollable のジェスチャーとして
 * 扱われないため、Pager をドラッグでページ送りできるようにする。
 * タッチ操作のプラットフォームでは Pager 自身が処理するので何もしない。
 */
@Composable
internal expect fun Modifier.pagerMouseDrag(pagerState: PagerState): Modifier
