package com.example.evgramacharge.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.EvStation
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.evgramacharge.ui.theme.*
import com.example.evgramacharge.viewmodel.EVViewModel

@Composable
fun HostDashboardScreen(viewModel: EVViewModel) {
    val host = viewModel.currentHost.value ?: return
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBg)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(Color.Gray.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.AccountCircle, contentDescription = null, modifier = Modifier.size(48.dp), tint = ElectricBlue)
                }
                
                Spacer(modifier = Modifier.width(16.dp))
                
                Column {
                    Text(text = host.name, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold))
                    Text(text = "ID: EVG-${host.id.take(6).uppercase()}", style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary))
                }
                
                Spacer(modifier = Modifier.weight(1f))
                
                StatusBadge(isOnline = host.isOnline)
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Availability Toggle Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = CardBg)
            ) {
                Row(
                    modifier = Modifier
                        .padding(24.dp)
                        .fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = if (host.isOnline) "You are Online" else "You are Offline",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = if (host.isOnline) ElectricGreen else Color.Red)
                        )
                        Text(text = "Visibility to users", style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary))
                    }
                    Switch(
                        checked = host.isOnline,
                        onCheckedChange = { viewModel.toggleHostStatus(host.id) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = ElectricGreen,
                            checkedTrackColor = ElectricGreen.copy(alpha = 0.3f)
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(text = "Station Stats", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
            Spacer(modifier = Modifier.height(16.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                StatCard(
                    title = "Socket",
                    value = host.socketType,
                    icon = Icons.Default.EvStation,
                    modifier = Modifier.weight(1f),
                    color = ElectricBlue
                )
                Spacer(modifier = Modifier.width(16.dp))
                StatCard(
                    title = "Price/Hr",
                    value = "₹${host.pricePerHour}",
                    icon = Icons.Default.Payments,
                    modifier = Modifier.weight(1f),
                    color = ElectricGreen
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                StatCard(
                    title = "Batteries",
                    value = host.batteriesAvailable.toString(),
                    icon = Icons.Default.ElectricBolt,
                    modifier = Modifier.weight(1f),
                    color = Color.Yellow
                )
                Spacer(modifier = Modifier.width(16.dp))
                StatCard(
                    title = "Earnings",
                    value = "₹0.00",
                    icon = Icons.Default.Payments,
                    modifier = Modifier.weight(1f),
                    color = ElectricGreen
                )
            }
        }
    }
}

@Composable
fun StatusBadge(isOnline: Boolean) {
    Surface(
        color = if (isOnline) ElectricGreen.copy(alpha = 0.2f) else Color.Red.copy(alpha = 0.2f),
        shape = RoundedCornerShape(12.dp)
    ) {
        Text(
            text = if (isOnline) "ONLINE" else "OFFLINE",
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelSmall.copy(
                color = if (isOnline) ElectricGreen else Color.Red,
                fontWeight = FontWeight.Bold
            )
        )
    }
}

@Composable
fun StatCard(title: String, value: String, icon: ImageVector, modifier: Modifier = Modifier, color: Color) {
    Card(
        modifier = modifier.height(120.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CardBg)
    ) {
        Column(
            modifier = Modifier.padding(16.dp).fillMaxSize(),
            verticalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = title, style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary))
            Text(text = value, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, color = Color.White))
        }
    }
}
