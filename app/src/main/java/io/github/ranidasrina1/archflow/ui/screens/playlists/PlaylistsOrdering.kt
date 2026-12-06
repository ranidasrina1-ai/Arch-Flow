package io.github.ranidasrina1.archflow.ui.screens.playlists

import io.github.ranidasrina1.archflow.data.model.PlaylistInfo
import io.github.ranidasrina1.archflow.data.playlist.PlaylistListOrder
import io.github.ranidasrina1.archflow.data.playlist.sortedFor
import io.github.ranidasrina1.archflow.ui.components.library.PlaylistOwnershipFilter

/**
 * Owned playlists lead saved ones in every order except [PlaylistListOrder.CUSTOM], where the
 * viewer's own arrangement decides.
 */
internal fun orderedPlaylists(
    owned: List<PlaylistInfo>,
    saved: List<PlaylistInfo>,
    filter: PlaylistOwnershipFilter,
    order: PlaylistListOrder,
): List<PlaylistInfo> =
    if (order == PlaylistListOrder.CUSTOM) {
        filter.select(owned, saved).sortedFor(order)
    } else {
        filter.select(owned.sortedFor(order), saved.sortedFor(order))
    }
