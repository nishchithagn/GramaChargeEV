package com.example.evgramacharge.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EvStation
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.evgramacharge.model.ChargingPoint
import com.example.evgramacharge.ui.theme.*
import com.example.evgramacharge.viewmodel.EVViewModel

@Composable
fun UserHomeScreen(
    viewModel: EVViewModel,
    onReserve: (ChargingPoint) -> Unit
) {
    val onlinePoints = viewModel.onlineChargingPoints.value

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBg)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
        ) {
            Spacer(modifier = Modifier.height(24.dp))
            
            Text(
                text = "Nearby Charging Points",
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            )
            
            Spacer(modifier = Modifier.height(20.dp))

            // Map Placeholder
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = CardBg)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(GlowGradient),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.LocationOn, contentDescription = null, tint = ElectricBlue, modifier = Modifier.size(40.dp))
                        Text("Simulated Map View", color = TextSecondary)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            if (onlinePoints.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No charging points available near you.", color = TextSecondary)
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    contentPadding = PaddingValues(bottom = 100.dp)
                ) {
                    items(onlinePoints) { point ->
                        ChargingPointCard(point = point, onReserve = { onReserve(point) })
                    }
                }
            }
        }
    }
}

@Composable
fun ChargingPointCard(point: ChargingPoint, onReserve: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = CardBg)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(ElectricBlue.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.EvStation, contentDescription = null, tint = ElectricBlue, modifier = Modifier.size(32.dp))
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(text = point.name, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                Text(text = point.location, style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary))
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Row(verticalAlignment = Alignment.CenterVertically) {
                    StationBadge(containerColor = ElectricGreen.copy(alpha = 0.2f), contentColor = ElectricGreen) {
                        Text(point.socketType)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = point.distance, style = MaterialTheme.typography.labelSmall.copy(color = ElectricBlue))
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(text = "₹${point.pricePerHour}/hr", style = MaterialTheme.typography.titleMedium.copy(color = ElectricGreen, fontWeight = FontWeight.Bold))
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = onReserve,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
                    modifier = Modifier.height(36.dp)
                ) {
                    Text("Reserve", fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
fun StationBadge(containerColor: Color, contentColor: Color, content: @Composable () -> Unit) {
    Surface(
        color = containerColor,
        contentColor = contentColor,
        shape = RoundedCornerShape(8.dp)
    ) {
        Box(modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)) {
            content()
        }
    }
}
