package com.example.restaurant.ui.theme.Screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessAlarm
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.PostAdd
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Today
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color

import androidx.compose.material3.*

@Composable
fun AdminFooterBar1(
    onHomeClick: () -> Unit,
    onCycleManaClick: () -> Unit,
) {
    BottomAppBar(
        containerColor = Color(0xFFE0F7FF),
        tonalElevation = 8.dp,
        contentPadding = PaddingValues(horizontal = 32.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            FloatingActionButton(
                onClick = onHomeClick,
                modifier = Modifier.size(72.dp),
                containerColor = MaterialTheme.colorScheme.primary,
                shape = CircleShape,
                elevation = FloatingActionButtonDefaults.elevation(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Today,
                    contentDescription = "Trang chủ",
                    modifier = Modifier.size(34.dp),
                    tint = Color.White
                )
            }

            FloatingActionButton(
                onClick = onCycleManaClick,
                modifier = Modifier.size(72.dp),
                containerColor = MaterialTheme.colorScheme.primary,
                shape = CircleShape,
                elevation = FloatingActionButtonDefaults.elevation(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.ShoppingBag,
                    contentDescription = "Quản lý chu trình",
                    modifier = Modifier.size(34.dp),
                    tint = Color.White
                )
            }

            FloatingActionButton(
                onClick = { },
                modifier = Modifier
                    .size(72.dp)
                    .padding(start = 32.dp),
                containerColor = MaterialTheme.colorScheme.primary,
                shape = CircleShape,
                elevation = FloatingActionButtonDefaults.elevation(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.AccessAlarm,
                    contentDescription = "Thêm điểm danh",
                    modifier = Modifier.size(34.dp),
                    tint = Color.White
                )
            }
        }
    }
}