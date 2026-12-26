package com.example.artspaceapp.ui

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.example.artspaceapp.R

data class ArtSpaceUiState(
    val currentArtworkIndex: Int = 1,
    @DrawableRes val imageRes: Int = R.drawable.impression__sunrise,
    @StringRes val titleRes: Int = R.string.artwork_1_title,
    @StringRes val artistRes: Int = R.string.artwork_1_artist,
    @StringRes val yearRes: Int = R.string.artwork_1_year
)
