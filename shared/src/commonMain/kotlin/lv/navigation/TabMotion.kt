package lv.navigation

import androidx.compose.animation.*
import androidx.compose.animation.core.tween

/** Shared-axis transition: destination order determines its horizontal direction. */
fun AnimatedContentTransitionScope<MainTab>.tabMotion(): ContentTransform {
    val forward = targetState.ordinal > initialState.ordinal
    val direction = if(forward) 1 else -1
    return (slideInHorizontally(tween(300)) { direction * (it * 0.08f).toInt() } + fadeIn(tween(150, 90))) togetherWith
        (slideOutHorizontally(tween(300)) { -direction * (it * 0.08f).toInt() } + fadeOut(tween(90)))
}
