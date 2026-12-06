package io.github.ranidasrina1.archflow.innertube.models.body

import io.github.ranidasrina1.archflow.innertube.models.Context
import kotlinx.serialization.Serializable

@Serializable
data class GetQueueBody(
    val context: Context,
    val videoIds: List<String>?,
    val playlistId: String?,
)
