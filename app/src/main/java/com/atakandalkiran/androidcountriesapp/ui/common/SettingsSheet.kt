package com.atakandalkiran.androidcountriesapp.ui.common

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.atakandalkiran.androidcountriesapp.R

/** Bottom sheet with a single action, shared by the Search and Saved settings. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsSheet(actionLabel: String, onAction: () -> Unit, onDismiss: () -> Unit) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Text(
            text = stringResource(R.string.settings_menu),
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )
        HorizontalDivider()
        Button(
            onClick = onAction,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(actionLabel)
        }
    }
}
