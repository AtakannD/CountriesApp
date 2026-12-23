package com.atakandalkiran.androidcountriesapp.ui.common

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import coil3.compose.AsyncImage
import com.atakandalkiran.androidcountriesapp.R
import com.atakandalkiran.androidcountriesapp.data.model.CountryInfos

@Composable
fun CountryFlag(country: CountryInfos, modifier: Modifier = Modifier) {
    AsyncImage(
        model = country.flagPng,
        contentDescription = stringResource(R.string.countryFlag),
        contentScale = ContentScale.Fit,
        modifier = modifier
    )
}
