package com.atakandalkiran.androidcountriesapp.ui.common

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.atakandalkiran.androidcountriesapp.R
import com.atakandalkiran.androidcountriesapp.data.model.CountryInfos

@Composable
fun CountryCard(
    country: CountryInfos,
    onClick: () -> Unit,
    onSavedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        modifier = modifier
            .fillMaxWidth()
            .height(112.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 8.dp)
        ) {
            CountryFlag(country, Modifier.size(width = 100.dp, height = 80.dp))
            Column(
                Modifier
                    .weight(1f)
                    .padding(start = 8.dp)
            ) {
                Text(
                    text = country.name.common,
                    fontSize = 16.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = country.name.official,
                    fontSize = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = stringResource(R.string.populationText) + country.countryPopulation,
                    fontSize = 12.sp
                )
            }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxHeight()
            ) {
                Spacer(Modifier.weight(1f))
                Text(text = country.cca2.orEmpty(), fontSize = 14.sp)
                SavedButton(isSaved = country.isFavorite, onSavedChange = onSavedChange)
            }
        }
    }
}

@Composable
private fun SavedButton(isSaved: Boolean, onSavedChange: (Boolean) -> Unit) {
    IconButton(onClick = { onSavedChange(!isSaved) }, modifier = Modifier.size(40.dp)) {
        Icon(
            painter = painterResource(
                if (isSaved) R.drawable.round_clear_18 else R.drawable.round_download_for_offline_18
            ),
            contentDescription = stringResource(
                if (isSaved) R.string.clear_country_from_saved_fragment else R.string.save_country
            ),
            tint = MaterialTheme.colorScheme.primary
        )
    }
}
