package com.infiunitech.netfrix.categories

import com.infiunitech.netfrix.CategoryContent
import com.infiunitech.netfrix.Movie
import com.infiunitech.netfrix.posters.Top10

// Top 10 Movies - with rankings
object TopTenMovies : CategoryContent {
    override val title = "Top 10 in Your Country Today"
    override val isOriginal = false
    override val isTop10 = true
    override val showProgressBar = false

    override val movies = listOf(
        Movie(
            id = "top10_1",
            title = "All of Us Are Dead",
            posterPath = Top10.LUPIN,
            isTop10 = true,
            top10Rank = 1
        ),
        Movie(
            id = "top10_2",
            title = "Vikings: Valhalla",
            posterPath = Top10.BIRD_BOX,
            isTop10 = true,
            top10Rank = 2
        ),
        Movie(
            id = "top10_3",
            title = "Inventing Anna",
            posterPath = Top10.THE_GRAY_MAN,
            isTop10 = true,
            top10Rank = 3
        ),
        Movie(
            id = "top10_4",
            title = "Texas Chainsaw Massacre",
            posterPath = Top10.RED_NOTICE,
            isTop10 = true,
            top10Rank = 4
        ),
        Movie(
            id = "top10_5",
            title = "Tall Girl 2",
            posterPath = Top10.ENOLA_HOLMES,
            isTop10 = true,
            top10Rank = 5
        ) ,
        Movie(
            id = "top10_6",
            title = "Tall Girl 2",
            posterPath = Top10.PROJECT_POWER,
            isTop10 = true,
            top10Rank = 6
        ), Movie(
            id = "top10_7",
            title = "Tall Girl 2",
            posterPath = Top10.EXTRACTION_2,
            isTop10 = true,
            top10Rank = 7
        ),
        Movie(
            id = "top10_8",
            title = "Tall Girl 2",
            posterPath = Top10.THE_UNFORGIVABLE,
            isTop10 = true,
            top10Rank = 8
        ),
        Movie(
            id = "top10_9",
            title = "Tall Girl 2",
            posterPath = Top10.THE_OLD_GUARD,
            isTop10 = true,
            top10Rank = 9
        ),
        Movie(
            id = "top10_10",
            title = "Tall Girl 2",
            posterPath = Top10.TROLL,
            isTop10 = true,
            top10Rank = 10
        )

    )
}