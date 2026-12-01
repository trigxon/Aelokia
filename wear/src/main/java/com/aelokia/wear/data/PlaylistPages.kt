package com.aelokia.wear.data

import com.aelokia.core.sync.WearPlaylistTracksResponse
import com.aelokia.core.sync.WearTrackItem

internal fun mergePlaylistPage(previous: List<WearTrackItem>, page: WearPlaylistTracksResponse): List<WearTrackItem> =
    when {
        page.offset == 0 -> page.tracks
        page.offset in 1..previous.size -> previous.take(page.offset) + page.tracks
        else -> previous
    }

internal fun unchangedPlaylistIds(previous: List<com.aelokia.core.sync.WearPlaylistItem>,
    next: List<com.aelokia.core.sync.WearPlaylistItem>): Set<String> {
    val versions = previous.associateBy { it.id }
    return next.filter { item -> versions[item.id]?.let {
        it.contentVersion == item.contentVersion && it.trackCount == item.trackCount
    } == true }.mapTo(mutableSetOf()) { it.id }
}
