package com.aelokia.music.ui.feed

import com.aelokia.music.data.feed.FeedData
import com.aelokia.music.data.generate.GeneratedTrack
import com.aelokia.music.data.music.HomeShelf
import com.aelokia.music.data.music.HomeShelfItem
import com.aelokia.music.data.music.YouTubeMusicTrack

// Project from the original feed so restoring exclusions also restores cached recommendations.
internal fun FeedUiState.withRecommendationExclusions(keys: Set<String>): FeedUiState {
    if (keys.isEmpty()) return this
    fun allowed(track: YouTubeMusicTrack) = GeneratedTrack(track.title, track.artist).key !in keys
    fun shelves(shelves: List<HomeShelf>) = shelves.map { shelf ->
        shelf.copy(items = shelf.items.filterNot { it is HomeShelfItem.Track && !allowed(it.track) })
    }
    fun FeedData.filtered() = copy(
        nativeShelves = shelves(nativeShelves),
        quickPicks = quickPicks.filter(::allowed),
        mixes = mixes.filter { allowed(it.seed) },
        becauseYouListenTo = becauseYouListenTo?.let { it.copy(items = it.items.filter(::allowed)) },
        freshFinds = freshFinds.filter(::allowed),
    )
    return copy(
        feedData = feedData.filtered(),
        lastCompletedFeed = lastCompletedFeed?.filtered(),
        pagedShelves = shelves(pagedShelves),
        chipShelves = shelves(chipShelves),
    )
}
