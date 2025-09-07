package com.infiunitech.netfrix

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Notifications
//import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import java.text.SimpleDateFormat
import java.util.*
import kotlin.random.Random



// Repository for New & Hot content
object NewAndHotRepository {
    // Image resources
    private object Images {
        const val SQUID_GAME = "https://image.tmdb.org/t/p/w500/dDlEmu3EZ0Pgg93K2SVNLCjCSvE.jpg"
        const val STRANGER_THINGS = "https://image.tmdb.org/t/p/w500/t6HIqrRAclMCA60NsSmeqe9RmNV.jpg"
        const val MONEY_HEIST = "https://image.tmdb.org/t/p/w500/9Gtg2DzBhmYamXBS1hKAhiwbBKS.jpg"
        const val WITCHER = "https://image.tmdb.org/t/p/w500/8I37NtDffNV7AZlDa7uDvvqhovU.jpg"
        const val CROWN = "https://image.tmdb.org/t/p/w500/rTmal9fDbwh5F0waol2hq35U4ah.jpg"
    }

    // Coming Soon content
    val comingSoonItems = listOf(
        ComingSoonItem(
            id = "cs_1",
            title = "Stranger Things 5",
            imageUrl = Images.STRANGER_THINGS,
            releaseDate = getRandomFutureDate(),
            description = "The epic adventure continues in Hawkins as the gang faces their greatest challenge yet. As the barrier between worlds weakens, new threats emerge that could change everything.",
            categories = listOf("Sci-Fi", "Horror", "Drama"),
            isNotificationSet = true
        ),
        ComingSoonItem(
            id = "cs_2",
            title = "Squid Game: Season 2",
            imageUrl = Images.SQUID_GAME,
            releaseDate = getRandomFutureDate(60),
            description = "The deadly games return with higher stakes and more dangerous challenges. New contestants must navigate treacherous alliances while the winners of the first games face unforeseen consequences.",
            categories = listOf("Thriller", "Drama", "Action")
        ),
        ComingSoonItem(
            id = "cs_3",
            title = "The Witcher: Blood Origin",
            imageUrl = Images.WITCHER,
            releaseDate = getRandomFutureDate(30),
            description = "An untold chapter in the world of The Witcher. Discover the origins of the first Witcher and the events that led to the pivotal Conjunction of the Spheres.",
            categories = listOf("Fantasy", "Action", "Adventure")
        ),
        ComingSoonItem(
            id = "cs_4",
            title = "The Crown: Final Season",
            imageUrl = Images.CROWN,
            releaseDate = getRandomFutureDate(90),
            description = "The award-winning drama concludes with a powerful exploration of the Royal Family's most challenging years, bringing the story into the modern era.",
            categories = listOf("Drama", "History", "Biography")
        )
    )

    // New on Netflix
    val newOnNetflixItems = listOf(
        NewOnNetflixItem(
            id = "new_1",
            title = "Money Heist: Korea",
            imageUrl = Images.MONEY_HEIST,
            addedDate = getRandomPastDate(7),
            description = "A genius strategist and his talented crew composed of top-class thieves attempt to pull off an unprecedented heist on the Korean Peninsula.",
            categories = listOf("Crime", "Drama", "Thriller")
        ),
        NewOnNetflixItem(
            id = "new_2",
            title = "Cyberpunk: Edgerunners",
            imageUrl = Images.SQUID_GAME,
            addedDate = getRandomPastDate(3),
            description = "In a dystopian future, a talented but reckless street kid aims to become an edgerunner — a mercenary outlaw also known as a cyberpunk.",
            categories = listOf("Animation", "Sci-Fi", "Action")
        ),
        NewOnNetflixItem(
            id = "new_3",
            title = "Shadow and Bone: Season 2",
            imageUrl = Images.STRANGER_THINGS,
            addedDate = getRandomPastDate(5),
            description = "Dark forces conspire against orphan mapmaker Alina Starkov when she unleashes an extraordinary power that could change the fate of her war-torn world.",
            categories = listOf("Fantasy", "Drama", "Adventure")
        )
    )

    // Everyone's Watching
    val everyonesWatchingItems = listOf(
        EveryonesWatchingItem(
            id = "ew_1",
            title = "Wednesday",
            imageUrl = Images.CROWN,
            description = "Smart, sarcastic and a little dead inside, Wednesday Addams investigates a murder spree while making new friends — and foes — at Nevermore Academy.",
            categories = listOf("Comedy", "Fantasy", "Horror")
        ),
        EveryonesWatchingItem(
            id = "ew_2",
            title = "Manifest",
            imageUrl = Images.WITCHER,
            description = "When a plane mysteriously lands years after takeoff, the people onboard return to a world that has moved on without them and face strange new realities.",
            categories = listOf("Drama", "Mystery", "Sci-Fi")
        ),
        EveryonesWatchingItem(
            id = "ew_3",
            title = "You: Season 4",
            imageUrl = Images.MONEY_HEIST,
            description = "A dangerously charming, intensely obsessive young man goes to extreme measures to insert himself into the lives of those he is transfixed by.",
            categories = listOf("Crime", "Drama", "Romance")
        )
    )

    // Helper functions to generate dates
    private fun getRandomFutureDate(maxDays: Int = 180): Date {
        val calendar = Calendar.getInstance()
        calendar.add(Calendar.DAY_OF_YEAR, Random.nextInt(7, maxDays))
        return calendar.time
    }

    private fun getRandomPastDate(maxDays: Int = 14): Date {
        val calendar = Calendar.getInstance()
        calendar.add(Calendar.DAY_OF_YEAR, -Random.nextInt(1, maxDays))
        return calendar.time
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewScreen(navController: NavController) {
    // Track selected tab
    var selectedTabIndex by remember { mutableStateOf(0) }
    val tabs = listOf("🔥 Coming Soon", "🆕 New on Netflix", "👀 Everyone's Watching")

    // Date formatter
    val dateFormatter = remember { SimpleDateFormat("MMM dd", Locale.getDefault()) }
    val monthFormatter = remember { SimpleDateFormat("MMM", Locale.getDefault()) }
    val dayFormatter = remember { SimpleDateFormat("dd", Locale.getDefault()) }

    Scaffold(
        containerColor = NetflixBlack,
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Text(
                            text = "New & Hot",
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = NetflixBlack
                    )
                )

                // Tabs
                ScrollableTabRow(
                    selectedTabIndex = selectedTabIndex,
                    containerColor = NetflixBlack,
                    contentColor = Color.White,
                    edgePadding = 16.dp,
                    divider = { }
                ) {
                    tabs.forEachIndexed { index, title ->
                        Tab(
                            selected = selectedTabIndex == index,
                            onClick = { selectedTabIndex = index },
                            text = {
                                Text(
                                    text = title,
                                    fontWeight = if (selectedTabIndex == index)
                                        FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            selectedContentColor = NetflixRed,
                            unselectedContentColor = Color.Gray
                        )
                    }
                }
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(NetflixBlack)
                .padding(paddingValues)
                .padding(bottom = 76.dp)
        ) {
            when (selectedTabIndex) {
                0 -> ComingSoonTab(NewAndHotRepository.comingSoonItems, dateFormatter, monthFormatter, dayFormatter)
                1 -> NewOnNetflixTab(NewAndHotRepository.newOnNetflixItems, dateFormatter)
                2 -> EveryonesWatchingTab(NewAndHotRepository.everyonesWatchingItems)
            }
        }
    }
}

@Composable
fun ComingSoonTab(
    items: List<ComingSoonItem>,
    dateFormatter: SimpleDateFormat,
    monthFormatter: SimpleDateFormat,
    dayFormatter: SimpleDateFormat
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(vertical = 8.dp)
    ) {
        items(items) { item ->
            ComingSoonItem(item, monthFormatter, dayFormatter)
        }
    }
}

@Composable
fun ComingSoonItem(
    item: ComingSoonItem,
    monthFormatter: SimpleDateFormat,
    dayFormatter: SimpleDateFormat
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp, horizontal = 8.dp)
    ) {
        // Date column
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .padding(horizontal = 8.dp)
                .width(60.dp)
        ) {
            Text(
                text = monthFormatter.format(item.releaseDate).uppercase(),
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
            Text(
                text = dayFormatter.format(item.releaseDate),
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp
            )
        }

        // Content column
        Column(
            modifier = Modifier.weight(1f)
        ) {
            // Movie image
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
            ) {
                Image(
                    painter = rememberAsyncImagePainter(item.imageUrl),
                    contentDescription = item.title,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(8.dp)),
                    contentScale = ContentScale.Crop
                )

                // Play button overlay
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(64.dp)
                        .clip(CircleShape())
                        .background(Color.Black.copy(alpha = 0.6f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = "Play Trailer",
                        tint = Color.White,
                        modifier = Modifier.size(40.dp)
                    )
                }

                // Notification button
                IconButton(
                    onClick = { /* Toggle notification */ },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                ) {
                    Icon(
                        imageVector = if (item.isNotificationSet)
                            Icons.Outlined.Notifications
                        else
                            Icons.Outlined.Notifications,
                        contentDescription = "Set Reminder",
                        tint = if (item.isNotificationSet) NetflixRed else Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Title
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = item.title,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    modifier = Modifier.weight(1f)
                )

                // Info button
                IconButton(onClick = { /* Show more info */ }) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "More Info",
                        tint = Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            val dateFormatter = SimpleDateFormat("MMMM d", Locale.getDefault())

            // Release info
            Text(
                text = "Coming on ${dateFormatter.format(item.releaseDate)}",
                color = Color.Gray,
                fontSize = 14.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Categories
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Start
            ) {
                item.categories.take(3).forEachIndexed { index, category ->
                    Text(
                        text = category,
                        color = Color.White,
                        fontSize = 12.sp
                    )

                    if (index < item.categories.size - 1 && index < 2) {
                        Text(
                            text = " • ",
                            color = Color.White,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Description
            Text(
                text = item.description,
                color = Color.Gray,
                fontSize = 14.sp,
                lineHeight = 20.sp
            )
        }
    }

    Divider(
        color = Color.DarkGray.copy(alpha = 0.5f),
        thickness = 1.dp,
        modifier = Modifier.padding(top = 16.dp)
    )
}

@Composable
fun NewOnNetflixTab(
    items: List<NewOnNetflixItem>,
    dateFormatter: SimpleDateFormat
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(vertical = 8.dp)
    ) {
        items(items) { item ->
            NewOnNetflixItem(item, dateFormatter)
        }
    }
}

@Composable
fun NewOnNetflixItem(
    item: NewOnNetflixItem,
    dateFormatter: SimpleDateFormat
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        // Header with title and date
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = item.title,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                modifier = Modifier.weight(1f))
        }

        Text(
            text = "Added ${dateFormatter.format(item.addedDate)}",
            color = Color.Gray,
            fontSize = 14.sp
        )
    }

    Spacer(modifier = Modifier.height(12.dp))

    // Movie image
    Image(
        painter = rememberAsyncImagePainter(item.imageUrl),
        contentDescription = item.title,
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp)
            .clip(RoundedCornerShape(8.dp)),
        contentScale = ContentScale.Crop
    )

    Spacer(modifier = Modifier.height(12.dp))

    // Categories
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Start
    ) {
        item.categories.take(3).forEachIndexed { index, category ->
            Text(
                text = category,
                color = Color.White,
                fontSize = 12.sp
            )

            if (index < item.categories.size - 1 && index < 2) {
                Text(
                    text = " • ",
                    color = Color.White,
                    fontSize = 12.sp
                )
            }
        }
    }

    Spacer(modifier = Modifier.height(8.dp))

    // Description
    Text(
        text = item.description,
        color = Color.Gray,
        fontSize = 14.sp,
        lineHeight = 20.sp
    )

    Spacer(modifier = Modifier.height(16.dp))

    // Action buttons
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        ActionButton(
            icon = Icons.Default.Add,
            text = "My List"
        )

        ActionButton(
            icon = Icons.Default.ThumbUp,
            text = "Rate"
        )

        ActionButton(
            icon = Icons.Default.Share,
            text = "Share"
        )

        ActionButton(
            icon = Icons.Default.PlayArrow,
            text = "Play"
        )
    }

    Divider(
        color = Color.DarkGray.copy(alpha = 0.5f),
        thickness = 1.dp,
        modifier = Modifier.padding(top = 16.dp)
    )
}


@Composable
fun EveryonesWatchingTab(items: List<EveryonesWatchingItem>) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(vertical = 8.dp)
    ) {
        items(items) { item ->
            EveryonesWatchingItem(item)
        }
    }
}

@Composable
fun EveryonesWatchingItem(item: EveryonesWatchingItem) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        // Title with match percentage
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = item.title,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                modifier = Modifier.weight(1f))
        }

        Box(
            modifier = Modifier
                .background(
                    color = Color.DarkGray,
                    shape = RoundedCornerShape(4.dp)
                )
                .padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            Text(
                text = "${item.matchPercentage}% Match",
                color = NetflixRed,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }

    Spacer(modifier = Modifier.height(12.dp))

    // Movie image
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp)
    ) {
        Image(
            painter = rememberAsyncImagePainter(item.imageUrl),
            contentDescription = item.title,
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(8.dp)),
            contentScale = ContentScale.Crop
        )

        // Play button overlay
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .size(64.dp)
                .clip(CircleShape())
                .background(Color.Black.copy(alpha = 0.6f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.PlayArrow,
                contentDescription = "Play",
                tint = Color.White,
                modifier = Modifier.size(40.dp)
            )
        }
    }

    Spacer(modifier = Modifier.height(12.dp))

    // Categories
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Start
    ) {
        item.categories.take(3).forEachIndexed { index, category ->
            Text(
                text = category,
                color = Color.White,
                fontSize = 12.sp
            )

            if (index < item.categories.size - 1 && index < 2) {
                Text(
                    text = " • ",
                    color = Color.White,
                    fontSize = 12.sp
                )
            }
        }
    }

    Spacer(modifier = Modifier.height(8.dp))

    // Description
    Text(
        text = item.description,
        color = Color.Gray,
        fontSize = 14.sp,
        lineHeight = 20.sp
    )

    Spacer(modifier = Modifier.height(16.dp))

    // Social context - why it's popular
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color.DarkGray.copy(alpha = 0.3f)
        ),
        shape = RoundedCornerShape(8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Warning,
                contentDescription = "Trending",
                tint = NetflixRed,
                modifier = Modifier.size(24.dp)
            )

            Spacer(modifier = Modifier.width(12.dp))

            Text(
                text = "Top 10 in your country today",
                color = Color.White,
                fontSize = 14.sp
            )
        }
    }

    Spacer(modifier = Modifier.height(16.dp))

    // Action buttons
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        ActionButton(
            icon = Icons.Default.Add,
            text = "My List"
        )

        ActionButton(
            icon = Icons.Default.ThumbUp,
            text = "Rate"
        )

        ActionButton(
            icon = Icons.Default.Share,
            text = "Share"
        )

        ActionButton(
            icon = Icons.Default.PlayArrow,
            text = "Play"
        )
    }

    Divider(
        color = Color.DarkGray.copy(alpha = 0.5f),
        thickness = 1.dp,
        modifier = Modifier.padding(top = 16.dp)
    )
}


@Composable
fun ActionButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icon,
            contentDescription = text,
            tint = Color.White,
            modifier = Modifier.size(24.dp)
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = text,
            color = Color.White,
            fontSize = 12.sp,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun CircleShape() = RoundedCornerShape(percent = 50)