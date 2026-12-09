package com.aelokia.music.ui.wrapped.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Person
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.aelokia.music.ui.common.ArtworkImage
import com.aelokia.music.ui.wrapped.data.WrappedArtist
import com.aelokia.music.ui.wrapped.data.WrappedColors
import com.aelokia.music.ui.wrapped.data.WrappedTrack
import com.aelokia.music.ui.wrapped.theme.LocalWrappedPalette

/** A song cover, fetched and cached exactly like covers everywhere else in the app. */
@Composable
fun WrappedTrackArtwork(
    track: WrappedTrack?,
    contentDescription: String,
    modifier: Modifier = Modifier,
) {
    val res = track?.coverRes
    if (res != null) {
        Image(painterResource(res), contentDescription, modifier, contentScale = ContentScale.Crop)
        return
    }
    ArtworkImage(
        name = track?.title.orEmpty(),
        artist = track?.artist.orEmpty(),
        embeddedUrl = track?.coverUrl,
        fallbackIcon = Icons.Rounded.MusicNote,
        modifier = modifier.background(LocalWrappedPalette.current.accent.copy(alpha = 0.28f)),
    )
}

/** An artist photo, fetched and cached exactly like artist images everywhere else in the app. */
@Composable
fun WrappedArtistPortrait(
    artist: WrappedArtist?,
    contentDescription: String,
    accentColor: Color = WrappedColors.OceanicJadeAccent,
    modifier: Modifier = Modifier,
) {
    val align = artist?.portraitAlignment ?: Alignment.TopCenter
    val res = artist?.portraitRes
    if (res != null) {
        Image(painterResource(res), contentDescription, modifier, alignment = align, contentScale = ContentScale.Crop)
        return
    }
    val name = artist?.name.orEmpty()
    ArtworkImage(
        name = "artist:$name",
        artist = name,
        embeddedUrl = artist?.portraitUrl,
        fallbackIcon = Icons.Rounded.Person,
        alignment = align,
        modifier = modifier.background(accentColor.copy(alpha = 0.32f)),
    )
}
