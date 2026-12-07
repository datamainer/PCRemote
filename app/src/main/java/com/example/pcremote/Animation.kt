package com.example.pcremote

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

private const val ANIMATION_DURATION = 320

private fun routeOrder(route: String?): Int = when (route) {
    NavRoutes.Home.route -> 0
    NavRoutes.Control.route -> 1
    NavRoutes.ColorTheme.route -> 2
    NavRoutes.Settings.route -> 3
    else -> 0
}

fun AnimatedContentTransitionScope<NavBackStackEntry>.directionalEnterTransition(): EnterTransition {
    val from = routeOrder(initialState.destination.route)
    val to = routeOrder(targetState.destination.route)
    val forward = to >= from
    return slideInHorizontally(
        initialOffsetX = { fullWidth -> if (forward) fullWidth / 3 else -fullWidth / 3 },
        animationSpec = tween(ANIMATION_DURATION, easing = FastOutSlowInEasing)
    ) + fadeIn(animationSpec = tween(ANIMATION_DURATION))
}

fun AnimatedContentTransitionScope<NavBackStackEntry>.directionalExitTransition(): ExitTransition {
    val from = routeOrder(initialState.destination.route)
    val to = routeOrder(targetState.destination.route)
    val forward = to >= from
    return slideOutHorizontally(
        targetOffsetX = { fullWidth -> if (forward) -fullWidth / 3 else fullWidth / 3 },
        animationSpec = tween(ANIMATION_DURATION, easing = FastOutSlowInEasing)
    ) + fadeOut(animationSpec = tween(ANIMATION_DURATION - 60))
}

fun AnimatedContentTransitionScope<NavBackStackEntry>.slideInRight(): EnterTransition {
    return slideInHorizontally(
        initialOffsetX = { it },
        animationSpec = tween(ANIMATION_DURATION)
    ) + fadeIn(animationSpec = tween(ANIMATION_DURATION))
}

fun AnimatedContentTransitionScope<NavBackStackEntry>.slideOutLeft(): ExitTransition {
    return slideOutHorizontally(
        targetOffsetX = { -it },
        animationSpec = tween(ANIMATION_DURATION)
    ) + fadeOut(animationSpec = tween(ANIMATION_DURATION))
}

fun AnimatedContentTransitionScope<NavBackStackEntry>.slideInLeft(): EnterTransition {
    return slideInHorizontally(
        initialOffsetX = { -it },
        animationSpec = tween(ANIMATION_DURATION)
    ) + fadeIn(animationSpec = tween(ANIMATION_DURATION))
}

fun AnimatedContentTransitionScope<NavBackStackEntry>.slideOutRight(): ExitTransition {
    return slideOutHorizontally(
        targetOffsetX = { it },
        animationSpec = tween(ANIMATION_DURATION)
    ) + fadeOut(animationSpec = tween(ANIMATION_DURATION))
}

fun defaultFadeIn(): EnterTransition = fadeIn(animationSpec = tween(ANIMATION_DURATION))
fun defaultFadeOut(): ExitTransition = fadeOut(animationSpec = tween(ANIMATION_DURATION))