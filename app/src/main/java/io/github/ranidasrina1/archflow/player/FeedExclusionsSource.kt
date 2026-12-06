package io.github.ranidasrina1.archflow.player

import io.github.ranidasrina1.archflow.data.recommendation.FeedExclusions

/** What the viewer hid, so autoplay picked outside the player screen skips it too. */
fun interface FeedExclusionsSource {
    suspend fun current(): FeedExclusions
}
