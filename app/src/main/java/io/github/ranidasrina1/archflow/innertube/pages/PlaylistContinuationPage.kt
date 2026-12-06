package io.github.ranidasrina1.archflow.innertube.pages

import io.github.ranidasrina1.archflow.innertube.models.SongItem

data class PlaylistContinuationPage(
    val songs: List<SongItem>,
    val continuation: String?,
)
