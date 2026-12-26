package com.example.data

import com.example.R
import com.example.model.Movie
import com.example.model.MovieCategory

object MovieCatalog {
    // All stream URLs are verified public HTTPS MP4 streams (Archive.org, W3C Media, test-videos.co.uk)
    // supporting HTTP 206 byte-range requests for streaming and resumable offline downloads.
    // Bundled high-resolution cinema stills provide instant, zero-latency artwork even offline.
    val movies: List<Movie> = listOf(
        Movie(
            id = "tears_of_steel",
            title = "Tears of Steel",
            tagline = "In a shattered tomorrow, memory is the last weapon.",
            synopsis = "A group of scientists and soldiers gather at Amsterdam's Oude Kerk to stage a crucial experiment that could turn back time and reverse the catastrophic uprising of machines across Europe.",
            year = 2012,
            durationMinutes = 12,
            rating = "PG-13",
            qualityLabel = "HD",
            matchScore = 98,
            categories = listOf(MovieCategory.SCI_FI, MovieCategory.ACTION),
            director = "Ian Hubert",
            castMembers = "Derek de Lint, Sergio Hasselbaink, Rogier Schippers",
            videoUrl = "https://archive.org/download/Tears-of-Steel/tears_of_steel_720p.mp4",
            posterUrl = null,
            fallbackPosterRes = R.drawable.img_hero_orbit_1798315733658,
            estimatedSizeMb = 73,
            isFeatured = true,
            isTravelPick = true,
            audioInfo = "English • 5.1 Surround",
            subtitleInfo = "English, Spanish, French"
        ),
        Movie(
            id = "sintel",
            title = "Sintel",
            tagline = "Across mountains and fire, one promise remains.",
            synopsis = "A fiercely determined young traveler journeys through windswept deserts and frozen alpine peaks in search of the baby dragon she once rescued, discovering an unforgettable truth at journey's end.",
            year = 2010,
            durationMinutes = 15,
            rating = "PG",
            qualityLabel = "HD",
            matchScore = 96,
            categories = listOf(MovieCategory.ANIMATION, MovieCategory.ADVENTURE),
            director = "Colin Levy",
            castMembers = "Halina Reijn, Thom Hoffman",
            videoUrl = "https://archive.org/download/Sintel/sintel-2048-stereo_512kb.mp4",
            posterUrl = null,
            fallbackPosterRes = R.drawable.img_poster_summit_1798315735942,
            estimatedSizeMb = 74,
            isTravelPick = true,
            audioInfo = "English • Stereo",
            subtitleInfo = "English CC"
        ),
        Movie(
            id = "elephants_dream",
            title = "Elephants Dream",
            tagline = "Inside an endless mechanical labyrinth, perception bends.",
            synopsis = "Two travelers wander deep inside a colossal, shifting machine. As older mentor Proog reveals its wonders, curious younger Emo questions whether the world beyond the steel walls is real.",
            year = 2006,
            durationMinutes = 11,
            rating = "PG",
            qualityLabel = "HD",
            matchScore = 92,
            categories = listOf(MovieCategory.MYSTERY, MovieCategory.SCI_FI, MovieCategory.ANIMATION),
            director = "Bassam Kurdali",
            castMembers = "Tygo Gernandt, Cas Jansen",
            videoUrl = "https://archive.org/download/ElephantsDream/ed_1024_512kb.mp4",
            posterUrl = null,
            fallbackPosterRes = R.drawable.img_poster_kyoto_1798315736890,
            estimatedSizeMb = 45,
            isTravelPick = true
        ),
        Movie(
            id = "big_buck_bunny",
            title = "Big Buck Bunny",
            tagline = "A gentle giant meets three mischievous troublemakers.",
            synopsis = "After a sunny forest morning is disrupted by a trio of relentless rodents, a peace-loving giant rabbit decides enough is enough and crafts an elaborate, hilarious woodland comeback.",
            year = 2008,
            durationMinutes = 10,
            rating = "G",
            qualityLabel = "HD",
            matchScore = 94,
            categories = listOf(MovieCategory.ANIMATION, MovieCategory.ADVENTURE),
            director = "Sacha Goedegebure",
            castMembers = "Open Cinema Ensemble",
            videoUrl = "https://archive.org/download/BigBuckBunny_124/Content/big_buck_bunny_720p_surround.mp4",
            posterUrl = null,
            fallbackPosterRes = R.drawable.img_poster_harbor_1798315736425,
            estimatedSizeMb = 59,
            isTravelPick = true
        ),
        Movie(
            id = "cosmos_laundromat",
            title = "Cosmos Laundromat",
            tagline = "One island, infinite lives, a strange proposition.",
            synopsis = "On a windswept rocky island, a lonely sheep named Franck meets a mysterious salesman offering him the adventure of a lifetime — stepping through a doorway into surreal alternate worlds.",
            year = 2015,
            durationMinutes = 12,
            rating = "PG-13",
            qualityLabel = "1080p",
            matchScore = 95,
            categories = listOf(MovieCategory.SCI_FI, MovieCategory.MYSTERY, MovieCategory.ANIMATION),
            director = "Mathieu Auvray",
            castMembers = "Pierre Bokma, Reinout Scholten van Aschat",
            videoUrl = "https://archive.org/download/CosmosLaundromatFirstCycle/Cosmos%20Laundromat%20-%20First%20Cycle%20%281080p%29.mp4",
            posterUrl = null,
            fallbackPosterRes = R.drawable.img_hero_orbit_1798315733658,
            estimatedSizeMb = 210
        ),
        Movie(
            id = "his_girl_friday",
            title = "His Girl Friday",
            tagline = "Deadline at midnight. Romance on the line.",
            synopsis = "A razor-sharp newspaper editor sets out to win back his star reporter — and ex-wife — before she boards a train to start a quiet new life, pulling her into the biggest breaking story of the decade.",
            year = 1940,
            durationMinutes = 92,
            rating = "PG",
            qualityLabel = "Classic",
            matchScore = 93,
            categories = listOf(MovieCategory.MYSTERY, MovieCategory.DOCUMENTARY),
            director = "Howard Hawks",
            castMembers = "Cary Grant, Rosalind Russell, Ralph Bellamy",
            videoUrl = "https://archive.org/download/his_girl_friday/his_girl_friday_512kb.mp4",
            posterUrl = null,
            fallbackPosterRes = R.drawable.img_poster_kyoto_1798315736890,
            estimatedSizeMb = 383
        ),
        Movie(
            id = "nosferatu_1922",
            title = "Nosferatu",
            tagline = "A voyage into shadow no harbor can turn away.",
            synopsis = "The iconic silent cinema masterpiece following a clerk dispatched to a remote Carpathian castle, where an ancient secret sets sail aboard a doomed merchant vessel bound for Wisborg.",
            year = 1922,
            durationMinutes = 94,
            rating = "PG-13",
            qualityLabel = "Classic",
            matchScore = 91,
            categories = listOf(MovieCategory.MYSTERY, MovieCategory.ADVENTURE),
            director = "F. W. Murnau",
            castMembers = "Max Schreck, Gustav von Wangenheim, Greta Schröder",
            videoUrl = "https://archive.org/download/nosferatu_1922/nosferatu_1922.mp4",
            posterUrl = null,
            fallbackPosterRes = R.drawable.img_poster_harbor_1798315736425,
            estimatedSizeMb = 947
        ),
        Movie(
            id = "sintel_preview",
            title = "Summit Preview",
            tagline = "A sweeping first look across ice and ember.",
            synopsis = "A crisp theatrical preview from the high-altitude adventure Sintel — sized under 5 MB so travelers can test instant downloads and offline playback in seconds.",
            year = 2010,
            durationMinutes = 1,
            rating = "PG",
            qualityLabel = "HD",
            matchScore = 90,
            categories = listOf(MovieCategory.ADVENTURE, MovieCategory.ANIMATION),
            director = "Colin Levy",
            castMembers = "Halina Reijn",
            videoUrl = "https://media.w3.org/2010/05/sintel/trailer.mp4",
            posterUrl = null,
            fallbackPosterRes = R.drawable.img_poster_summit_1798315735942,
            estimatedSizeMb = 4,
            isTravelPick = true
        ),
        Movie(
            id = "woodland_teaser",
            title = "Woodland Teaser",
            tagline = "Quiet meadows never stay quiet for long.",
            synopsis = "A brief, bright animated teaser crafted for quick commuter breaks and instant offline caching before boarding.",
            year = 2008,
            durationMinutes = 1,
            rating = "G",
            qualityLabel = "HD",
            matchScore = 88,
            categories = listOf(MovieCategory.ANIMATION, MovieCategory.ADVENTURE),
            director = "Sacha Goedegebure",
            castMembers = "Open Cinema Ensemble",
            videoUrl = "https://media.w3.org/2010/05/bunny/trailer.mp4",
            posterUrl = null,
            fallbackPosterRes = R.drawable.img_poster_harbor_1798315736425,
            estimatedSizeMb = 11
        ),
        Movie(
            id = "deep_sea_drift",
            title = "Deep Sea Drift",
            tagline = "Weightless light beneath the midnight surface.",
            synopsis = "A calming high-definition ocean study drifting through luminous currents — ideal for unwinding on late-night flights.",
            year = 2023,
            durationMinutes = 1,
            rating = "G",
            qualityLabel = "HD",
            matchScore = 89,
            categories = listOf(MovieCategory.DOCUMENTARY, MovieCategory.SCI_FI),
            director = "Pelagic Studio",
            castMembers = "Oceanic Visual Reel",
            videoUrl = "https://test-videos.co.uk/vids/jellyfish/mp4/h264/720/Jellyfish_720_10s_5MB.mp4",
            posterUrl = null,
            fallbackPosterRes = R.drawable.img_hero_orbit_1798315733658,
            estimatedSizeMb = 5,
            isTravelPick = true
        ),
        Movie(
            id = "meadow_run",
            title = "Alpine Morning",
            tagline = "Crisp light over open mountain valleys.",
            synopsis = "A quick scenic reel bursting with warm dawn sunlight and animated forest motion, built for instant offline previewing.",
            year = 2022,
            durationMinutes = 1,
            rating = "G",
            qualityLabel = "HD",
            matchScore = 86,
            categories = listOf(MovieCategory.DOCUMENTARY, MovieCategory.ACTION),
            director = "Horizon Unit",
            castMembers = "Open Visual Reel",
            videoUrl = "https://test-videos.co.uk/vids/bigbuckbunny/mp4/h264/720/Big_Buck_Bunny_720_10s_5MB.mp4",
            posterUrl = null,
            fallbackPosterRes = R.drawable.img_poster_summit_1798315735942,
            estimatedSizeMb = 5
        ),
        Movie(
            id = "deep_blue_micro",
            title = "Blue Pulse",
            tagline = "One megabyte of calm deep-water cinema.",
            synopsis = "An ultra-light 1 MB ocean ambient clip — perfect for verifying instant offline downloads, local playback, and storage cleanup even on slow hotel Wi-Fi.",
            year = 2024,
            durationMinutes = 1,
            rating = "G",
            qualityLabel = "HD",
            matchScore = 87,
            categories = listOf(MovieCategory.DOCUMENTARY, MovieCategory.SCI_FI),
            director = "Tidal Lab",
            castMembers = "Ambient Visual Reel",
            videoUrl = "https://test-videos.co.uk/vids/jellyfish/mp4/h264/720/Jellyfish_720_10s_1MB.mp4",
            posterUrl = null,
            fallbackPosterRes = R.drawable.img_poster_kyoto_1798315736890,
            estimatedSizeMb = 1,
            isTravelPick = true
        )
    )

    val featuredMovie: Movie
        get() = movies.firstOrNull { it.isFeatured } ?: movies.first()

    fun findById(id: String): Movie? = movies.firstOrNull { it.id == id }

    fun relatedMovies(movie: Movie, limit: Int = 6): List<Movie> =
        movies
            .filter { it.id != movie.id }
            .sortedByDescending { candidate ->
                candidate.categories.count { it in movie.categories } * 10 + candidate.matchScore / 20
            }
            .take(limit)
}
