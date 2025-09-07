package com.infiunitech.netfrix

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import coil.compose.rememberAsyncImagePainter
import com.infiunitech.netfrix.categories.TopTenMovies
import com.infiunitech.netfrix.posters.Top10

// Netflix colors as constants
val NetflixRed = Color(0xFFE50914)
val NetflixBlack = Color(0xFF000000)

// Define an interface for category content
interface CategoryContent {
    val title: String
    val movies: List<Movie>
    val isOriginal: Boolean
    val isTop10: Boolean
    val showProgressBar: Boolean
}

// Object to hold all movie data - organized by category
object NetflixContent {
    // Movie posters and backdrop images
    private object Images {
        // Featured backdrop
        const val STRANGER_THINGS_BACKDROP = "https://image.tmdb.org/t/p/original/56v2KjBlU4XaOv9rVYEQypROD7P.jpg"

        // Posters
        const val SQUID_GAME = "https://image.tmdb.org/t/p/w500/dDlEmu3EZ0Pgg93K2SVNLCjCSvE.jpg"
        const val STRANGER_THINGS = "https://image.tmdb.org/t/p/w500/t6HIqrRAclMCA60NsSmeqe9RmNV.jpg"
        const val MONEY_HEIST = "https://image.tmdb.org/t/p/w500/9Gtg2DzBhmYamXBS1hKAhiwbBKS.jpg"
        const val WITCHER = "https://image.tmdb.org/t/p/w500/8I37NtDffNV7AZlDa7uDvvqhovU.jpg"
        const val CROWN = "https://image.tmdb.org/t/p/w500/rTmal9fDbwh5F0waol2hq35U4ah.jpg"
    }

    // Featured content
    val featuredMovie = Movie(
        id = "stranger_things",
        title = "Stranger Things",
        posterPath = Images.STRANGER_THINGS,
        backdropPath = Images.STRANGER_THINGS_BACKDROP,
        categories = listOf("Sci-Fi", "Horror", "Drama"),
        isTop10 = true,
        top10Rank = 2
    )

    // All category data organized in proper data classes
    val categories = listOf(
        NetflixOriginals,
        TrendingNow,
        ContinueWatching,
        TopTenMovies,
        MyList,
        WatchAgain,
        NewReleases
    )

    // Netflix Originals - specialized content with pre-defined movies
    object NetflixOriginals : CategoryContent {
        override val title = "Netflix Originals"
        override val isOriginal = true
        override val isTop10 = false
        override val showProgressBar = false

        override val movies = listOf(
            Movie(
                id = "squid_game",
                title = "Squid Game",
                posterPath = Images.SQUID_GAME,
                categories = listOf("Thriller", "Drama", "Action"),
                isOriginal = true
            ),
            Movie(
                id = "money_heist",
                title = "Money Heist",
                posterPath = Images.MONEY_HEIST,
                categories = listOf("Crime", "Drama"),
                isOriginal = true
            ),
            Movie(
                id = "witcher",
                title = "The Witcher",
                posterPath = Images.WITCHER,
                categories = listOf("Fantasy", "Action", "Adventure"),
                isOriginal = true
            ),
            Movie(
                id = "crown",
                title = "The Crown",
                posterPath = Images.CROWN,
                categories = listOf("Drama", "History"),
                isOriginal = true
            ),
            Movie(
                id = "stranger_things_thumb",
                title = "Stranger Things",
                posterPath = Images.STRANGER_THINGS,
                categories = listOf("Sci-Fi", "Horror", "Drama"),
                isOriginal = true
            )
        )
    }

    // Trending Now
    object TrendingNow : CategoryContent {
        override val title = "Trending Now"
        override val isOriginal = false
        override val isTop10 = false
        override val showProgressBar = false

        override val movies = listOf(
            Movie(
                id = "trending_1",
                title = "Red Notice",
                posterPath = Images.SQUID_GAME
            ),
            Movie(
                id = "trending_2",
                title = "Don't Look Up",
                posterPath = Images.CROWN
            ),
            Movie(
                id = "trending_3",
                title = "The Adam Project",
                posterPath = Images.MONEY_HEIST
            ),
            Movie(
                id = "trending_4",
                title = "Uncharted",
                posterPath = Images.WITCHER
            ),
            Movie(
                id = "trending_5",
                title = "The Gray Man",
                posterPath = Images.STRANGER_THINGS
            )
        )
    }

    // Continue Watching - with progress bars
    object ContinueWatching : CategoryContent {
        override val title = "Continue Watching"
        override val isOriginal = false
        override val isTop10 = false
        override val showProgressBar = true

        override val movies = listOf(
            Movie(
                id = "continue_1",
                title = "Ozark",
                posterPath = Images.WITCHER,
                watchProgress = 0.7f
            ),
            Movie(
                id = "continue_2",
                title = "Breaking Bad",
                posterPath = Images.SQUID_GAME,
                watchProgress = 0.3f
            ),
            Movie(
                id = "continue_3",
                title = "Lost in Space",
                posterPath = Images.CROWN,
                watchProgress = 0.6f
            ),
            Movie(
                id = "continue_4",
                title = "Peaky Blinders",
                posterPath = Images.MONEY_HEIST,
                watchProgress = 0.9f
            )
        )
    }

    // My List
    object MyList : CategoryContent {
        override val title = "My List"
        override val isOriginal = false
        override val isTop10 = false
        override val showProgressBar = false

        override val movies = listOf(
            Movie(
                id = "mylist_1",
                title = "Dark",
                posterPath = Images.CROWN
            ),
            Movie(
                id = "mylist_2",
                title = "House of Cards",
                posterPath = Images.STRANGER_THINGS
            ),
            Movie(
                id = "mylist_3",
                title = "Black Mirror",
                posterPath = Images.WITCHER
            ),
            Movie(
                id = "mylist_4",
                title = "Stranger Things",
                posterPath = Images.SQUID_GAME
            )
        )
    }

    // Watch Again
    object WatchAgain : CategoryContent {
        override val title = "Watch Again"
        override val isOriginal = false
        override val isTop10 = false
        override val showProgressBar = false

        override val movies = listOf(
            Movie(
                id = "watchagain_1",
                title = "Narcos",
                posterPath = Images.MONEY_HEIST
            ),
            Movie(
                id = "watchagain_2",
                title = "Lupin",
                posterPath = Images.SQUID_GAME
            ),
            Movie(
                id = "watchagain_3",
                title = "YOU",
                posterPath = Images.WITCHER
            ),
            Movie(
                id = "watchagain_4",
                title = "Emily in Paris",
                posterPath = Images.CROWN
            )
        )
    }

    // New Releases
    object NewReleases : CategoryContent {
        override val title = "New Releases"
        override val isOriginal = false
        override val isTop10 = false
        override val showProgressBar = false

        override val movies = listOf(
            Movie(
                id = "new_1",
                title = "Archive 81",
                posterPath = Images.STRANGER_THINGS
            ),
            Movie(
                id = "new_2",
                title = "Don't Look Up",
                posterPath = Images.CROWN
            ),
            Movie(
                id = "new_3",
                title = "After Life",
                posterPath = Images.MONEY_HEIST
            ),
            Movie(
                id = "new_4",
                title = "Cobra Kai",
                posterPath = Images.SQUID_GAME
            )
        )
    }
}

// Gradient overlay as a reusable component
val NetflixGradientOverlay = Brush.verticalGradient(
    colors = listOf(
        Color.Transparent,
        Color.Transparent,
        NetflixBlack.copy(alpha = 0.5f),
        NetflixBlack.copy(alpha = 0.8f),
        NetflixBlack.copy(alpha = 0.95f),
        NetflixBlack
    )
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(navController: NavController) {

    val validMovieIds = listOf(
        "top10_1", "top10_2", "top10_3", "top10_4", "top10_5",
        "top10_6", "top10_7", "top10_8", "top10_9", "top10_10"
    )


    val randomMovieId = validMovieIds.random()


    Scaffold(
        containerColor = NetflixBlack,
        topBar = {
            NetflixTopAppBar()
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(NetflixBlack)
                .padding(paddingValues)
                .padding(bottom = 72.dp)
        ) {
            item {
                // Featured banner content
                FeaturedContent(
                    movie = NetflixContent.featuredMovie,
                    onPlayClick = { /* Handle play click */ },
                    onInfoClick = {
                        // Navigate to movie info screen when info button is clicked
                        navController.navigate(AppScreens.InFo.createRoute(randomMovieId))

                    }
                )

                Spacer(modifier = Modifier.height(16.dp))
            }

            // Dynamically add all categories
            NetflixContent.categories.forEach { category ->
                item {
                    MovieSection(
                        category = category,
                        navController = navController
                    )

                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NetflixTopAppBar() {
    TopAppBar(
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Netflix Logo
                Text(
                    text = "FilMeE",
                    style = MaterialTheme.typography.headlineMedium,
                    color = NetflixRed,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.End
                ) {
                    // TV Shows button
                    TextButton(onClick = { /* Handle TV Shows click */ }) {
                        Text(
                            text = "TV Shows",
                            color = Color.White,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }

                    // Movies button
                    TextButton(onClick = { /* Handle Movies click */ }) {
                        Text(
                            text = "Movies",
                            color = Color.White,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    // Categories dropdown
                    TextButton(
                        onClick = { /* Handle categories click */ },
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Text(
                            text = "Categories",
                            color = Color.White,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Icon(
                            imageVector = Icons.Default.ArrowDropDown,
                            contentDescription = "Categories",
                            tint = Color.White
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    // Profile image
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color.Red)
                    )
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = NetflixBlack
        )
    )
}

@Composable
fun FeaturedContent(
    movie: Movie,
    onPlayClick: () -> Unit,
    onInfoClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(500.dp)
    ) {
        // Featured movie backdrop
        Image(
            painter = rememberAsyncImagePainter(movie.backdropPath),
            contentDescription = movie.title,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        // Gradient overlay
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(brush = NetflixGradientOverlay)
        )

        // Content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.Bottom,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top 10 badge if applicable
            if (movie.isTop10) {
                Row(
                    modifier = Modifier.padding(bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "#${movie.top10Rank} in Movies Today",
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Categories
            Row(
                modifier = Modifier.padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                movie.categories.take(3).forEachIndexed { index, category ->
                    Text(
                        text = category,
                        color = Color.White,
                        style = MaterialTheme.typography.bodySmall
                    )

                    if (index < movie.categories.size - 1 && index < 2) {
                        Text(
                            text = " • ",
                            color = Color.White,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }

            // Action buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                // Play button
                Button(
                    onClick = onPlayClick,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White
                    ),
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier.width(120.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = "Play",
                        tint = Color.Black
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Play",
                        color = Color.Black,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Bold
                        )
                    )
                }

                // My List button
                OutlinedButton(
                    onClick = { /* Add to my list */ },
                    border = BorderStroke(1.dp, Color.White),
                    shape = RoundedCornerShape(4.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = Color.Transparent,
                        contentColor = Color.White
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Add to My List",
                        tint = Color.White
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "My List",
                        color = Color.White
                    )
                }

                // Info button
                OutlinedButton(
                    onClick = onInfoClick,
                    border = BorderStroke(1.dp, Color.White),
                    shape = RoundedCornerShape(4.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = Color.Transparent,
                        contentColor = Color.White
                    )
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Info,
                        contentDescription = "More Info",
                        tint = Color.White
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Info",
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
fun MovieSection(
    category: CategoryContent,
    navController: NavController
) {
    val validMovieIds = listOf(
        "top10_1", "top10_2", "top10_3", "top10_4", "top10_5",
        "top10_6", "top10_7", "top10_8", "top10_9", "top10_10"
    )

// Step 2: Select one randomly
    val randomMovieId = validMovieIds.random()
    Column {
        Text(
            text = category.title,
            style = MaterialTheme.typography.titleMedium,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(category.movies) { movie ->
                MovieItem(
                    movie = movie,
                    isOriginal = category.isOriginal || movie.isOriginal,
                    isTop10 = category.isTop10 && movie.isTop10 && movie.top10Rank != null,
                    showProgressBar = category.showProgressBar && movie.watchProgress != null,
                    onMovieClick = {
                        navController.navigate(AppScreens.InFo.createRoute(randomMovieId))
                    }
                )
            }
        }
    }
}

@Composable
fun MovieItem(
    movie: Movie,
    isOriginal: Boolean = false,
    isTop10: Boolean = false,
    showProgressBar: Boolean = false,
    onMovieClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .width(if (isOriginal) 140.dp else 110.dp)
            .height(if (isOriginal) 200.dp else 160.dp)
            .clip(RoundedCornerShape(4.dp))
            .clickable(onClick = onMovieClick)
    ) {
        // If it's a Top 10 item, show the rank
        if (isTop10 && movie.top10Rank != null) {
            Box(
                modifier = Modifier
                    .width(if (isOriginal) 140.dp else 110.dp)
                    .height(160.dp)
                    .padding(start = 8.dp)
            ) {
                // Movie Image
                Image(
                    painter = rememberAsyncImagePainter(movie.posterPath),
                    contentDescription = movie.title,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(4.dp)),
                    contentScale = ContentScale.Crop
                )

                // Rank Number Overlapping Left
                Text(
                    text = movie.top10Rank.toString(),
                    style = MaterialTheme.typography.displayMedium,
                    color = Color.Red,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .zIndex(2f)
                        .background(
                            Color.Black.copy(alpha = 0.6f),
                            shape = RoundedCornerShape(4.dp)
                        )
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        } else {
            // Regular movie poster
            Image(
                painter = rememberAsyncImagePainter(movie.posterPath),
                contentDescription = movie.title,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )

            // Netflix logo for originals
            if (isOriginal) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp)
                        .align(Alignment.BottomStart)
                ) {
                    Text(
                        text = "N",
                        color = NetflixRed,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "SERIES",
                        color = Color.White,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier
                            .padding(start = 20.dp, top = 8.dp)
                    )
                }
            }

            // Progress bar for continue watching
            if (showProgressBar && movie.watchProgress != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(2.dp)
                        .background(Color.DarkGray)
                        .align(Alignment.BottomCenter)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(movie.watchProgress)
                            .background(NetflixRed)
                    )
                }
            }
        }
    }
}