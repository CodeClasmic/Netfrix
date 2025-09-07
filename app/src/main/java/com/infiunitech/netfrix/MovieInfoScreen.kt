package com.infiunitech.netfrix

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import com.infiunitech.netfrix.categories.TopTenMovies
import kotlin.random.Random

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MovieInfoScreen(navController: NavController, movieId: String) {
    // Find the movie from TopTenMovies
    val movie = TopTenMovies.movies.find { it.id == movieId }

    // If movie not found, show error
    if (movie == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Movie not found",
                color = Color.White,
                style = MaterialTheme.typography.headlineMedium
            )
        }
        return
    }

    // Create some basic additional info for the movie
    val year = remember { Random.nextInt(2018, 2023) }
    val rating = remember { listOf("TV-MA", "TV-14", "PG-13", "R").random() }
    val duration = remember { "${Random.nextInt(1, 3)}h ${Random.nextInt(1, 60)}m" }
    val description = remember {
        "Lorem ipsum dolor sit amet, consectetur adipiscing elit. Praesent sed justo vel est malesuada lacinia. Nulla facilisi. Proin tincidunt, neque vel malesuada vestibulum, turpis metus faucibus urna, sed bibendum purus nulla nec quam."
    }
    val matchPercentage = remember { Random.nextInt(70, 99) }

    // Toggle for expanded description
    var isDescriptionExpanded by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = Color.Black,
        topBar = {
            TopAppBar(
                title = { },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { /* Cast to TV */ }) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Cast",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent
                )
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
                .padding(paddingValues),
        ) {
            // Movie poster with overlay
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(250.dp)
                ) {
                    // Backdrop image
                    Image(
                        painter = rememberAsyncImagePainter(movie.posterPath),
                        contentDescription = movie.title,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )

                    // Gradient overlay
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                brush = Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        Color.Transparent,
                                        Color.Black.copy(alpha = 0.5f),
                                        Color.Black.copy(alpha = 0.8f),
                                        Color.Black
                                    )
                                )
                            )
                    )

                    // Play button
                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .align(Alignment.Center)
                            .clip(CircleShape)
                            .background(Color.White),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = "Play",
                            tint = Color.Black,
                            modifier = Modifier.size(40.dp)
                        )
                    }

                    // Top 10 badge if applicable
                    if (movie.isTop10 && movie.top10Rank != null) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(16.dp)
                                .background(
                                    color = Color.Red,
                                    shape = RoundedCornerShape(4.dp)
                                )
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "TOP ${movie.top10Rank}",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }

            // Movie title and details
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    // Title
                    Text(
                        text = movie.title,
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Year, rating, duration
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = year.toString(),
                            color = Color.Gray,
                            fontSize = 14.sp
                        )

                        Text(
                            text = " • ",
                            color = Color.Gray,
                            fontSize = 14.sp
                        )

                        Text(
                            text = rating,
                            color = Color.Gray,
                            fontSize = 14.sp,
                            modifier = Modifier
                                .background(
                                    color = Color.DarkGray,
                                    shape = RoundedCornerShape(2.dp)
                                )
                                .padding(horizontal = 4.dp, vertical = 1.dp)
                        )

                        Text(
                            text = " • ",
                            color = Color.Gray,
                            fontSize = 14.sp
                        )

                        Text(
                            text = duration,
                            color = Color.Gray,
                            fontSize = 14.sp
                        )

                        Spacer(modifier = Modifier.weight(1f))

                        // Match percentage
                        Text(
                            text = "${matchPercentage}% Match",
                            color = Color.Green,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Play button
                    Button(
                        onClick = { /* Play movie */ },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White,
                            contentColor = Color.Black
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = "Play",
                            tint = Color.Black
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Play",
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Download button
                    Button(
                        onClick = { /* Download movie */ },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.DarkGray,
                            contentColor = Color.White
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Favorite,
                            contentDescription = "Download",
                            tint = Color.White
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Download",
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Description
                    Text(
                        text = description,
                        color = Color.White,
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        maxLines = if (isDescriptionExpanded) Int.MAX_VALUE else 3,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.clickable { isDescriptionExpanded = !isDescriptionExpanded }
                    )

                    Spacer(modifier = Modifier.height(16.dp))
                }
            }

            // Action buttons
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    ActionButton2(
                        icon = Icons.Default.Add,
                        text = "My List"
                    )

                    ActionButton2(
                        icon = Icons.Default.ThumbUp,
                        text = "Rate"
                    )

                    ActionButton2(
                        icon = Icons.Default.Share,
                        text = "Share"
                    )

                    ActionButton2(
                        icon = Icons.Default.ArrowDropDown,
                        text = "Download"
                    )
                }

                Divider(
                    color = Color.DarkGray.copy(alpha = 0.5f),
                    thickness = 1.dp,
                    modifier = Modifier.padding(vertical = 16.dp, horizontal = 16.dp)
                )
            }

            // Similar content - just show a few movie posters
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Text(
                        text = "More Like This",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Just show other movies from Top 10 as similar
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val similarMovies = TopTenMovies.movies.filter { it.id != movie.id }.take(5)
                        items(similarMovies) { similarMovie ->
                            Column(
                                modifier = Modifier
                                    .width(120.dp)
                                    .clickable {
                                        navController.navigate("movie_info/${similarMovie.id}")
                                    }
                            ) {
                                // Movie poster
                                Image(
                                    painter = rememberAsyncImagePainter(similarMovie.posterPath),
                                    contentDescription = similarMovie.title,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(180.dp)
                                        .clip(RoundedCornerShape(4.dp)),
                                    contentScale = ContentScale.Crop
                                )

                                Spacer(modifier = Modifier.height(4.dp))

                                // Movie title
                                Text(
                                    text = similarMovie.title,
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )

                                // Random match percentage
                                val matchPercentage = remember { Random.nextInt(70, 99) }
                                Text(
                                    text = "$matchPercentage% Match",
                                    color = Color.Green,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ActionButton2(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        IconButton(
            onClick = { /* Action */ },
            modifier = Modifier
                .size(48.dp)
                .background(
                    color = Color.DarkGray.copy(alpha = 0.3f),
                    shape = CircleShape
                )
        ) {
            Icon(
                imageVector = icon,
                contentDescription = text,
                tint = Color.White
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = text,
            color = Color.White,
            fontSize = 12.sp
        )
    }
}