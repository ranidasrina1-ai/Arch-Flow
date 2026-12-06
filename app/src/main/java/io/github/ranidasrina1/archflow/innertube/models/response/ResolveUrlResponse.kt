package io.github.ranidasrina1.archflow.innertube.models.response

import io.github.ranidasrina1.archflow.innertube.models.NavigationEndpoint
import kotlinx.serialization.Serializable

@Serializable
data class ResolveUrlResponse(
    val endpoint: NavigationEndpoint? = null,
)
