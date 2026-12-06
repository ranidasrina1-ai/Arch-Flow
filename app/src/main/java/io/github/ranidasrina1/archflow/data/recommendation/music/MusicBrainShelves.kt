package io.github.ranidasrina1.archflow.data.recommendation.music

import io.github.ranidasrina1.archflow.data.music.model.MusicTrack
import io.github.ranidasrina1.archflow.data.music.model.audioMusicOnly

/** The On Repeat shelf as the Music page, its widget and its shuffle all show it. */
suspend fun MusicBrainEngine.onRepeatShelf(): List<MusicTrack> = heavyRotationTracks(ON_REPEAT_POOL).audioMusicOnly()

private const val ON_REPEAT_POOL = 16
