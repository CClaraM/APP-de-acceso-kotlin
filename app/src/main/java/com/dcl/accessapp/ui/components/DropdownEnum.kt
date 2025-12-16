package com.dcl.accessapp.ui.components

import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.clickable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.Icons
import androidx.compose.ui.Alignment
import androidx.compose.material.icons.filled.ArrowDropDown

@Composable
fun <T> DropdownEnum(
    title: String,
    items: List<T>,
    selected: T,
    onSelect: (T) -> Unit,
    displayMapper: (String) -> String = { it }
) {
    var expanded by remember { mutableStateOf(false) }

    // Label seguro para cualquier T
    val selectedLabel =
        if (selected is String) displayMapper(selected)
        else selected.toString()

    Column {
        Text(title, modifier = Modifier.padding(bottom = 4.dp))

        // 🔥 BOTÓN VISUAL
        Surface(
            tonalElevation = 2.dp,
            shadowElevation = 4.dp,
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier
                .fillMaxWidth()
                .clickable { expanded = true }
        ) {
            Row(
                modifier = Modifier
                    .padding(horizontal = 14.dp, vertical = 12.dp)
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = selectedLabel,
                    modifier = Modifier.weight(1f)
                )

                Icon(
                    imageVector = Icons.Default.ArrowDropDown,
                    contentDescription = null
                )
            }
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            items.forEach { item ->

                val label =
                    if (item is String) displayMapper(item)
                    else item.toString()

                DropdownMenuItem(
                    text = { Text(label) },
                    onClick = {
                        expanded = false
                        onSelect(item)
                    }
                )
            }
        }
    }
}
