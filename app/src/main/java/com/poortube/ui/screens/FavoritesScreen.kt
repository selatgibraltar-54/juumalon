package com.poortube.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.poortube.data.model.ChildProfile
import com.poortube.data.model.VideoItem
import com.poortube.ui.components.VideoCard
import com.poortube.ui.theme.DarkText
import com.poortube.ui.theme.PoorTubeRed
import com.poortube.ui.theme.SubtitleText

@Composable
fun FavoritesScreen(
    activeProfile: ChildProfile?,
    favoriteVideos: List<VideoItem>,
    onVideoClick: (VideoItem) -> Unit,
    onFavoriteToggle: (VideoItem) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF9FAFC))
            .testTag("favorites_screen")
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "Video Favorit ${activeProfile?.name ?: "Adik"} ❤️",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = DarkText
            )
            Text(
                text = "Koleksi video yang paling disukai si kecil",
                fontSize = 13.sp,
                color = SubtitleText
            )
        }

        if (favoriteVideos.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Outlined.FavoriteBorder,
                        contentDescription = null,
                        tint = PoorTubeRed.copy(alpha = 0.5f),
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Belum Ada Video Favorit",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = DarkText
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Tekan tombol tanda hati (❤️) pada video yang adik sukai agar tersimpan di sini!",
                        fontSize = 13.sp,
                        color = SubtitleText,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(favoriteVideos) { video ->
                    VideoCard(
                        video = video,
                        isFavorite = true,
                        onVideoClick = { onVideoClick(video) },
                        onFavoriteToggle = { onFavoriteToggle(video) }
                    )
                }
            }
        }
    }
}
