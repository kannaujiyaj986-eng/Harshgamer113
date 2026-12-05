package com.example.data

object SupportedGames {
    val ALL: List<String> = listOf(
        "BGMI",
        "PUBG Mobile",
        "CODM",
        "Valorant",
        "Fortnite",
        "Apex Legends",
        "GTA V",
        "Roblox",
        "Clash Royale",
        "Clash of Clans",
        "Brawl Stars",
        "Mobile Legends",
        "Standoff 2",
        "Counter-Strike 2",
        "Call of Duty: Warzone",
        "Rocket League",
        "EA FC Mobile",
        "eFootball",
        "Genshin Impact",
        "Overwatch 2",
        "Rainbow Six Siege",
        "League of Legends",
        "Dota 2",
        "Asphalt 9",
        "Among Us",
        "Fall Guys",
        "Ludo King",
        "Chess"
    )

    val FILTERS: List<String> = listOf("All") + ALL

    fun defaultModeAndMap(game: String): Pair<String, String> = when (game.trim()) {
        "BGMI" -> "Squad TPP" to "Erangel"
        "PUBG Mobile" -> "Classic Squad" to "Miramar"
        "CODM" -> "5v5 SnD" to "Standoff"
        "Valorant" -> "5v5 Custom" to "Ascent"
        "Fortnite" -> "Zero Build Squads" to "Battle Royale Island"
        "Apex Legends" -> "Trios Ranked" to "World's Edge"
        "GTA V" -> "Online Heist" to "Los Santos"
        "Roblox" -> "Custom Lobby" to "Arena Hub"
        "Clash Royale" -> "1v1 Ladder" to "Legendary Arena"
        "Clash of Clans" -> "Clan War 5v5" to "Home Village"
        "Brawl Stars" -> "3v3 Gem Grab" to "Brawl Arena"
        "Mobile Legends" -> "5v5 Ranked" to "Land of Dawn"
        "Standoff 2" -> "5v5 Competitive" to "Sandstone"
        "Counter-Strike 2" -> "5v5 Premier" to "Mirage"
        "Call of Duty: Warzone" -> "Quads Battle Royale" to "Urzikstan"
        "Rocket League" -> "3v3 Soccar" to "DFH Stadium"
        "EA FC Mobile" -> "Head to Head" to "Champions Arena"
        "eFootball" -> "1v1 Dream Team" to "eFootball Stadium"
        "Genshin Impact" -> "Co-Op Domain" to "Teyvat"
        "Overwatch 2" -> "5v5 Escort" to "King's Row"
        "Rainbow Six Siege" -> "5v5 Bomb" to "Oregon"
        "League of Legends" -> "5v5 Draft" to "Summoner's Rift"
        "Dota 2" -> "5v5 Captains" to "Radiant Arena"
        "Asphalt 9" -> "Multiplayer Rush" to "San Francisco"
        "Among Us" -> "10-Player Lobby" to "The Skeld"
        "Fall Guys" -> "Knockout Squads" to "Blunderdome"
        "Ludo King" -> "4-Player Classic" to "Royal Board"
        "Chess" -> "Blitz 5+0" to "Tournament Board"
        else -> "Custom Match" to "Arena"
    }
}
