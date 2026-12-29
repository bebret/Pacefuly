package com.example.pacefuly.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.navigation.NavBackStackEntry

private const val DURATION = 320
private const val FADE_DURATION = 220

val pacefulyEnterTransition: AnimatedContentTransitionScope<NavBackStackEntry>.() -> EnterTransition = {
    slideInHorizontally(
        animationSpec = tween(DURATION, easing = FastOutSlowInEasing),
        initialOffsetX = { it / 4 },
    ) + fadeIn(animationSpec = tween(FADE_DURATION))
}

val pacefulyExitTransition: AnimatedContentTransitionScope<NavBackStackEntry>.() -> ExitTransition = {
    slideOutHorizontally(
        animationSpec = tween(DURATION, easing = FastOutSlowInEasing),
        targetOffsetX = { -it / 8 },
    ) + fadeOut(animationSpec = tween(FADE_DURATION))
}

val pacefulyPopEnterTransition: AnimatedContentTransitionScope<NavBackStackEntry>.() -> EnterTransition = {
    slideInHorizontally(
        animationSpec = tween(DURATION, easing = FastOutSlowInEasing),
        initialOffsetX = { -it / 8 },
    ) + fadeIn(animationSpec = tween(FADE_DURATION))
}

val pacefulyPopExitTransition: AnimatedContentTransitionScope<NavBackStackEntry>.() -> ExitTransition = {
    slideOutHorizontally(
        animationSpec = tween(DURATION, easing = FastOutSlowInEasing),
        targetOffsetX = { it / 4 },
    ) + fadeOut(animationSpec = tween(FADE_DURATION))
}
