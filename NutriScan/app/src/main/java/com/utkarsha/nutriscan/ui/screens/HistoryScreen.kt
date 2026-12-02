package com.utkarsha.nutriscan.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.utkarsha.nutriscan.data.NutriSampleData
import com.utkarsha.nutriscan.model.ProductScan
import com.utkarsha.nutriscan.ui.components.ProductScanItemCard
import com.utkarsha.nutriscan.ui.theme.*

@Composable
fun HistoryScreen(
    onScanSelected: (ProductScan) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedFilter by remember { mutableStateOf("All") }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(NutriBackground)
            .padding(horizontal = 20.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Scan History",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.ExtraBold
                )

                // Category Filter Pills
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = NutriCardSurface
                ) {
                    Row(
                        modifier = Modifier.padding(3.dp),
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        listOf("All", "Flagged", "Favs").forEach { filter ->
                            val isSelected = selectedFilter == filter
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isSelected) NutriGreenPrimary else androidx.compose.ui.graphics.Color.Transparent)
                                    .clickable { selectedFilter = filter }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = filter,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) androidx.compose.ui.graphics.Color.White else NutriTextSecondary
                                )
                            }
                        }
                    }
                }
            }
        }

        // Section: Today
        item {
            Text(
                text = "TODAY, OCT 27",
                style = MaterialTheme.typography.labelSmall,
                color = NutriTextMuted,
                letterSpacing = 1.sp
            )
        }

        items(NutriSampleData.sampleScans.take(2)) { scan ->
            ProductScanItemCard(
                scan = scan,
                onClick = { onScanSelected(scan) }
            )
        }

        // Section: Earlier this week
        item {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "EARLIER THIS WEEK",
                style = MaterialTheme.typography.labelSmall,
                color = NutriTextMuted,
                letterSpacing = 1.sp
            )
        }

        items(NutriSampleData.sampleScans.drop(1)) { scan ->
            ProductScanItemCard(
                scan = scan,
                onClick = { onScanSelected(scan) }
            )
        }
    }
}
