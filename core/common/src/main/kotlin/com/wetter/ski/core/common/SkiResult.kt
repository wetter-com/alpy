package com.wetter.ski.core.common

/**
 * Result of a repository call. Mirrors the web app's convention where API helpers
 * return `null` on failure (mapped to [Empty]) and throw on unexpected errors ([Error]).
 */
sealed interface SkiResult<out T> {
    data class Success<T>(val value: T) : SkiResult<T>
    data object Empty : SkiResult<Nothing>
    data class Error(val cause: Throwable) : SkiResult<Nothing>
}

inline fun <T, R> SkiResult<T>.map(transform: (T) -> R): SkiResult<R> = when (this) {
    is SkiResult.Success -> SkiResult.Success(transform(value))
    is SkiResult.Empty -> this
    is SkiResult.Error -> this
}

fun <T> SkiResult<T>.getOrNull(): T? = (this as? SkiResult.Success)?.value
