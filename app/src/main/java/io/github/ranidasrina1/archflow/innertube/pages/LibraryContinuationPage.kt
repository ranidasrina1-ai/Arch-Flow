package io.github.ranidasrina1.archflow.innertube.pages

import io.github.ranidasrina1.archflow.innertube.models.YTItem

data class LibraryContinuationPage(
    val items: List<YTItem>,
    val continuation: String?,
)
