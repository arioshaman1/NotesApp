package com.example.notesapp.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.notesapp.presentation.viewmodel.NotesViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateNoteScreen(
    viewModel: NotesViewModel,
    onNavigateBack: () -> Unit
) {
    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    var selectedColor by remember { mutableStateOf(0xFF6C63FF) }
    var selectedTags by remember { mutableStateOf(listOf<String>()) }
    var tagInput by remember { mutableStateOf("") }
    
    val colors = listOf(
        0xFF6C63FF,  // Purple
        0xFFFF6B6B,  // Red
        0xFF4ECDC4,  // Teal
        0xFFFFD93D,  // Yellow
        0xFF6BCF7F,  // Green
        0xFFF97E6B,  // Orange
        0xFFB4D7FF,  // Light Blue
        0xFFE6B3FF   // Pink
    )
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("New Note") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    Button(
                        onClick = {
                            if (title.isNotEmpty() || content.isNotEmpty()) {
                                viewModel.createNote(
                                    title = title.ifEmpty { "Untitled" },
                                    content = content,
                                    color = selectedColor,
                                    tags = selectedTags
                                )
                                onNavigateBack()
                            }
                        },
                        modifier = Modifier.padding(end = 16.dp)
                    ) {
                        Text("Save")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Title
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Title") },
                textStyle = MaterialTheme.typography.titleLarge,
                singleLine = true
            )
            
            // Content
            OutlinedTextField(
                value = content,
                onValueChange = { content = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
                placeholder = { Text("Start typing...") },
                textStyle = MaterialTheme.typography.bodyMedium
            )
            
            // Color Picker
            Text("Note Color", style = MaterialTheme.typography.titleMedium)
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(colors) { color ->
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(color))
                            .clickable { selectedColor = color }
                            .then(
                                if (selectedColor == color)
                                    Modifier.border(
                                        2.dp,
                                        Color.White,
                                        RoundedCornerShape(8.dp)
                                    )
                                else Modifier
                            )
                    )
                }
            }
            
            // Tags
            Text("Tags (optional)", style = MaterialTheme.typography.titleMedium)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = tagInput,
                    onValueChange = { tagInput = it },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    placeholder = { Text("Add tag") },
                    singleLine = true
                )
                Button(
                    onClick = {
                        if (tagInput.isNotEmpty() && tagInput !in selectedTags) {
                            selectedTags = selectedTags + tagInput
                            tagInput = ""
                        }
                    }
                ) {
                    Text("Add")
                }
            }
            
            // Tags Display
            if (selectedTags.isNotEmpty()) {
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(selectedTags) { tag ->
                        AssistChip(
                            onClick = {
                                selectedTags = selectedTags.filter { it != tag }
                            },
                            label = { Text(tag) }
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
        }

    }

}

