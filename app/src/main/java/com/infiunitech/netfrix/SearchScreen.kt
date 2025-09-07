package com.infiunitech.netfrix

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.Text


import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import com.infiunitech.netfrix.categories.TopTenMovies

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(navController: NavController) {
    // State for search query
    var searchQuery by remember { mutableStateOf("") }

    // Get movies from TopTenMovies
    val allMovies = TopTenMovies.movies

    // Filter movies based on search query
    val searchResults = remember(searchQuery) {
        if (searchQuery.trim().isNotEmpty()) {
            // Show all matching results when searching
            allMovies.filter { it.title.contains(searchQuery, ignoreCase = true) }
        } else {
            // Show only first 8 movies by default
            allMovies.take(8)
        }
    }

    Scaffold(
        containerColor = Color.Black,
        topBar = {
            TopAppBar(
                title = { Text("Search", color = Color.White) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Black
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search titles", color = Color.Gray) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search",
                        tint = Color.White
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(
                                imageVector = Icons.Default.Clear,
                                contentDescription = "Clear",
                                tint = Color.Gray
                            )
                        }
                    }
                },
//                colors = OutlinedTextFieldDefaults.colors(
//                    focusedBorderColor = Color.Red,
//                    unfocusedBorderColor = Color.Gray,
//                    cursorColor = Color.White,
//                    focusedTextColor = Color.White,
//                    unfocusedTextColor = Color.White,
//                    containerColor = Color.DarkGray
//                ),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                singleLine = true
            )

            // Header text
            Text(
                text = if (searchQuery.isEmpty())
                    "Popular Searches"
                else
                    "Search Results",
                style = MaterialTheme.typography.titleLarge,
                color = Color.Red,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(vertical = 8.dp)
            )

            // Search Results
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(bottom = 76.dp)
            ) {
                if (searchResults.isEmpty() && searchQuery.isNotEmpty()) {
                    item {
                        Text(
                            text = "No results found for \"$searchQuery\"",
                            color = Color.White,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 16.dp)
                        )
                    }
                } else {
                    items(searchResults) { movie ->
                        SearchResultItem(movie)
                    }
                }
            }
        }
    }
}

@Composable
fun SearchResultItem(movie: Movie) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .clickable { /* Handle click */ },
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Movie poster
        Image(
            painter = rememberAsyncImagePainter(model = movie.posterPath),
            contentDescription = movie.title,
            modifier = Modifier
                .width(80.dp)
                .height(120.dp)
                .clip(RoundedCornerShape(4.dp)),
            contentScale = ContentScale.Crop
        )

        Spacer(modifier = Modifier.width(16.dp))

        // Movie title and details
        Column {
            Text(
                text = movie.title,
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )

            if (movie.isTop10 && movie.top10Rank != null) {
                Text(
                    text = "Top ${movie.top10Rank} in Movies Today",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.Gray
                )
            }
        }
    }

    Divider(color = Color.DarkGray.copy(alpha = 0.5f))
}