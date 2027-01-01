package com.echox.app.model

data class Track(
    val id: String,
    val title: String,
    val artist: String,
    val album: String,
    val durationLabel: String,
    val sourceUri: String? = null,
    val durationMs: Long = 0L
)
