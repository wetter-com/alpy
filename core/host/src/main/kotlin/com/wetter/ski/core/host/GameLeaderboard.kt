package com.wetter.ski.core.host

/**
 * The Snow Rush online leaderboard (Supabase): project URL and publishable key. Blank = the game stays offline;
 * it goes online only with [ConsentPurpose.GAME_LEADERBOARD].
 */
data class GameLeaderboard(val url: String, val key: String) {
    val configured: Boolean get() = url.isNotBlank() && key.isNotBlank()
}
