package com.example.notesapp.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import android.content.Context
import androidx.compose.ui.platform.LocalContext
import com.example.notesapp.data.repository.NotesRepositoryImpl
import com.example.notesapp.presentation.viewmodel.NotesViewModel
import com.example.notesapp.presentation.screens.NotesListScreen
import com.example.notesapp.presentation.screens.NoteDetailScreen
import com.example.notesapp.presentation.screens.CreateNoteScreen
import com.example.notesapp.presentation.screens.SearchScreen

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val context = LocalContext.current
    val viewModel = remember {
        NotesViewModel(NotesRepositoryImpl(context))
    }
    
    NavHost(navController = navController, startDestination = "notes_list") {
        composable("notes_list") {
            NotesListScreen(
                viewModel = viewModel,
                onNavigateToDetail = { noteId ->
                    navController.navigate("note_detail/$noteId")
                },
                onNavigateToCreate = {
                    navController.navigate("create_note")
                },
                onNavigateToSearch = {
                    navController.navigate("search")
                }
            )
        }
        
        composable("create_note") {
            CreateNoteScreen(
                viewModel = viewModel,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
        
        composable("note_detail/{noteId}") { backStackEntry ->
            val noteId = backStackEntry.arguments?.getString("noteId") ?: return@composable
            NoteDetailScreen(
                viewModel = viewModel,
                noteId = noteId,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
        
        composable("search") {
            SearchScreen(
                viewModel = viewModel,
                onNavigateBack = {
                    navController.popBackStack()
                },
                onNavigateToDetail = { noteId ->
                    navController.navigate("note_detail/$noteId")
                }
            )
        }
    }
}