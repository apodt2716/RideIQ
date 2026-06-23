package com.rideiq.app.overlay

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun OverlayView(
    uiState: OverlayUiState = OverlayUiState(),
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .widthIn(min = 220.dp, max = 280.dp)
            .shadow(
                elevation = 10.dp,
                shape = RoundedCornerShape(8.dp),
            )
            .background(
                color = Color(0xEE111827),
                shape = RoundedCornerShape(8.dp),
            )
            .padding(16.dp),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            BasicText(
                text = uiState.appName,
                style = TextStyle(
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                ),
            )

            BasicText(
                text = "Ride Score: ${uiState.rideScore}",
                style = TextStyle(
                    color = Color(0xFFD1D5DB),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                ),
            )

            Spacer(modifier = Modifier.height(4.dp))

            RideInfoRow(label = "Fare:", value = uiState.fare)
            RideInfoRow(label = "Distance:", value = uiState.distance)

            BasicText(
                text = uiState.earningsPerKm,
                style = TextStyle(
                    color = Color(0xFF34D399),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                ),
            )

            BasicText(
                text = uiState.verdict,
                style = TextStyle(
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                ),
            )
        }
    }
}

@Composable
private fun RideInfoRow(
    label: String,
    value: String,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        BasicText(
            text = label,
            style = TextStyle(
                color = Color(0xFF9CA3AF),
                fontSize = 14.sp,
            ),
        )
        BasicText(
            text = value,
            style = TextStyle(
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
            ),
        )
    }
}
