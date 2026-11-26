package com.wetter.ski.feature.game

/** Where Snow Rush shows: not at all, in the half-height sheet, or full screen. */
enum class GameMode { HIDDEN, SHEET, FULL }

/** A finished Snow Rush run, as the game reports it: [flakes] are the ones collected in this run. */
data class GameRun(val score: Int, val distance: Int, val animal: String, val flakes: Int)
