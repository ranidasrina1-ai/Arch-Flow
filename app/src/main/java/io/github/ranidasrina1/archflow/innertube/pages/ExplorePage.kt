package io.github.ranidasrina1.archflow.innertube.pages

import io.github.ranidasrina1.archflow.innertube.models.AlbumItem

data class ExplorePage(
    val newReleaseAlbums: List<AlbumItem>,
    val moodAndGenres: List<MoodAndGenres.Item>,
)
