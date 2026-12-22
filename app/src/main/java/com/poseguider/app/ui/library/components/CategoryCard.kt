package com.poseguider.app.ui.library.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.poseguider.app.ui.theme.LuminaGlassCard
import com.poseguider.app.ui.theme.LuminaIconSquircle
import com.poseguider.app.ui.theme.LuminaNavy
import com.poseguider.app.ui.theme.LuminaNavySubtle
import com.poseguider.app.ui.theme.LuminaTomato
import com.poseguider.app.ui.theme.LuminaTypography

@Composable
fun CategoryCard(
    title: String,
    subtitle: String,
    iconContent: @Composable () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    LuminaGlassCard(
        modifier = modifier
            .fillMaxWidth()
            .height(86.dp),
        cornerRadius = 28.dp,
        enableInteractive3D = true,
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.Center)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                LuminaIconSquircle(
                    size = 56.dp,
                    cornerRadius = 20.dp
                ) {
                    iconContent()
                }

                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = title,
                        color = LuminaNavy,
                        style = LuminaTypography.headlineSmall
                    )
                    Text(
                        text = subtitle,
                        color = LuminaNavySubtle,
                        style = LuminaTypography.bodySmall
                    )
                }
            }

            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = LuminaTomato,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}
