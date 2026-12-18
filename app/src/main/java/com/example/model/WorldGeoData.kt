package com.example.model

enum class CityFaction {
    ALLIED,
    ADVERSARY
}

enum class LabelOffset {
    TOP,
    BOTTOM,
    LEFT,
    RIGHT
}

data class MapCity(
    val name: String,
    val lat: Float,
    val lon: Float,
    val faction: CityFaction,
    val labelOffset: LabelOffset = LabelOffset.RIGHT
) {
    val normX: Float get() = WorldGeoData.lonToNormX(lon)
    val normY: Float get() = WorldGeoData.latToNormY(lat)
    val sectorIndex: Int get() = WorldGeoData.latLonToSector(lat, lon)
}

data class RegionLabel(
    val name: String,
    val lat: Float,
    val lon: Float,
    val isOcean: Boolean = false
)

object WorldGeoData {
    const val MIN_LON = -180f
    const val MAX_LON = 180f
    const val MAX_LAT = 85f
    const val MIN_LAT = -60f

    fun lonToNormX(lon: Float): Float = ((lon - MIN_LON) / (MAX_LON - MIN_LON)).coerceIn(0f, 1f)

    fun latToNormY(lat: Float): Float = ((MAX_LAT - lat) / (MAX_LAT - MIN_LAT)).coerceIn(0f, 1f)

    fun latLonToSector(lat: Float, lon: Float): Int {
        val nx = lonToNormX(lon)
        val ny = latToNormY(lat)
        val col = (nx * GameContent.WAR_COLS).toInt().coerceIn(0, GameContent.WAR_COLS - 1)
        val row = (ny * GameContent.WAR_ROWS).toInt().coerceIn(0, GameContent.WAR_ROWS - 1)
        return row * GameContent.WAR_COLS + col
    }

    val SECTOR_NAMES = listOf(
        // Row 0: 85°N .. 48.75°N
        "ALASKA / BERING",
        "CANADA / HUDSON",
        "GREENLAND / N.ATL",
        "EUROPE / NORDICS",
        "SIBERIA / URALS",
        "FAR EAST / OKHOTSK",
        // Row 1: 48.75°N .. 12.5°N
        "N.E. PACIFIC",
        "N. & C. AMERICA",
        "MID-ATLANTIC W.",
        "MED / MIDEAST / N.AF",
        "C. ASIA / INDIA",
        "E. ASIA / JAPAN",
        // Row 2: 12.5°N .. -23.75°S
        "CENTRAL PACIFIC",
        "ANDES / AMAZON",
        "BRAZIL / S.ATL",
        "C. & E. AFRICA",
        "INDIAN OCEAN / SE.A",
        "OCEANIA / CORAL SEA",
        // Row 3: -23.75°S .. -60°S
        "S.E. PACIFIC",
        "PATAGONIA / CHILE",
        "S. ATLANTIC / ARG.",
        "S. AFRICA / CAPE",
        "W. AUSTRALIA / IND.",
        "E. AUSTRALIA / NZ"
    )

    // Real-world coastline polygons in (latitude, longitude) degrees
    val COASTLINES: List<List<Pair<Float, Float>>> = listOf(
        // 1. North & Central America
        listOf(
            71.3f to -156.5f, 70.2f to -143.0f, 69.5f to -133.0f, 70.5f to -122.0f,
            68.5f to -110.0f, 70.0f to -95.0f, 68.0f to -82.0f, 63.0f to -78.0f,
            58.0f to -78.0f, 52.0f to -80.0f, 56.0f to -88.0f, 62.0f to -93.0f,
            64.0f to -82.0f, 62.5f to -75.0f, 60.0f to -65.0f, 53.0f to -56.0f,
            47.0f to -53.0f, 45.0f to -61.0f, 44.0f to -66.0f, 41.5f to -70.0f,
            40.5f to -74.0f, 37.0f to -76.0f, 32.0f to -80.8f, 25.2f to -80.2f,
            26.0f to -82.0f, 30.0f to -84.0f, 29.0f to -90.0f, 26.0f to -97.2f,
            21.0f to -97.0f, 18.5f to -94.0f, 21.5f to -88.0f, 18.0f to -88.0f,
            15.8f to -84.0f, 11.0f to -83.7f, 9.0f to -79.5f, 8.0f to -77.5f,
            7.5f to -80.5f, 10.5f to -85.8f, 14.0f to -91.5f, 16.0f to -98.0f,
            20.5f to -105.5f, 24.0f to -107.0f, 31.0f to -114.0f, 23.0f to -110.0f,
            32.5f to -117.1f, 34.5f to -120.5f, 38.0f to -123.0f, 43.0f to -124.5f,
            48.4f to -124.7f, 51.0f to -128.0f, 55.0f to -133.0f, 59.5f to -140.0f,
            60.0f to -149.0f, 55.0f to -162.0f, 59.0f to -162.0f, 63.0f to -165.0f,
            65.6f to -168.0f, 68.5f to -166.5f
        ),
        // 2. Greenland
        listOf(
            83.5f to -34.0f, 81.5f to -17.0f, 76.0f to -19.0f, 70.0f to -22.0f,
            65.5f to -37.0f, 60.0f to -44.0f, 64.0f to -52.0f, 69.0f to -54.0f,
            74.0f to -57.0f, 77.5f to -70.0f, 81.5f to -55.0f
        ),
        // 3. Iceland
        listOf(
            66.3f to -23.5f, 66.2f to -15.5f, 64.5f to -13.8f, 63.5f to -19.5f, 64.2f to -22.8f
        ),
        // 4. Cuba
        listOf(
            21.9f to -84.9f, 23.1f to -82.0f, 22.0f to -77.5f, 20.1f to -74.2f, 19.9f to -77.5f, 21.5f to -81.5f
        ),
        // 5. South America
        listOf(
            11.0f to -75.0f, 12.2f to -71.5f, 10.5f to -66.0f, 10.0f to -61.5f,
            6.5f to -57.0f, 4.0f to -51.5f, 0.0f to -49.5f, -3.0f to -41.0f,
            -5.8f to -35.2f, -13.0f to -38.5f, -22.9f to -42.0f, -25.5f to -48.5f,
            -34.0f to -53.5f, -38.5f to -58.5f, -42.5f to -64.0f, -48.0f to -66.0f,
            -55.0f to -67.5f, -54.0f to -72.5f, -46.5f to -75.0f, -40.0f to -73.8f,
            -33.0f to -71.7f, -20.0f to -70.2f, -15.0f to -75.5f, -5.0f to -81.3f,
            -2.0f to -80.5f, 4.0f to -77.5f, 8.5f to -77.3f
        ),
        // 6. Great Britain & Ireland
        listOf(
            58.6f to -5.0f, 58.6f to -3.0f, 57.5f to -1.8f, 55.5f to -1.6f,
            52.9f to 1.7f, 51.3f to 1.4f, 50.1f to -5.7f, 52.0f to -5.2f,
            53.4f to -3.1f, 55.0f to -5.0f, 57.0f to -5.9f
        ),
        listOf(
            55.2f to -7.5f, 54.0f to -6.0f, 52.2f to -6.4f, 51.5f to -9.8f, 53.5f to -10.1f
        ),
        // 7. Eurasia (Iberia -> Scandinavia -> Siberia -> Kamchatka -> SE Asia -> India -> Arabia -> Anatolia -> Med)
        listOf(
            36.0f to -5.6f, 37.0f to -9.0f, 43.0f to -9.3f, 43.5f to -2.0f,
            48.4f to -4.7f, 51.0f to 2.0f, 53.5f to 7.0f, 57.0f to 8.5f,
            55.0f to 12.5f, 59.0f to 10.5f, 60.5f to 5.0f, 65.0f to 11.0f,
            70.5f to 20.0f, 71.1f to 27.5f, 69.5f to 32.0f, 66.5f to 41.0f,
            68.5f to 54.0f, 72.5f to 70.0f, 73.5f to 85.0f, 77.5f to 104.0f,
            73.5f to 125.0f, 71.0f to 145.0f, 69.5f to 165.0f, 66.0f to 179.5f,
            64.5f to 173.0f, 60.0f to 166.0f, 52.0f to 156.5f, 57.0f to 156.0f,
            61.0f to 155.0f, 59.0f to 140.0f, 53.5f to 141.0f, 43.0f to 132.0f,
            40.0f to 129.0f, 35.1f to 129.0f, 35.0f to 126.5f, 39.5f to 124.0f,
            38.5f to 118.0f, 36.0f to 120.5f, 31.2f to 121.8f, 25.0f to 119.5f,
            22.2f to 114.2f, 20.5f to 107.0f, 16.0f to 108.3f, 9.0f to 105.0f,
            13.5f to 100.5f, 6.0f to 103.5f, 1.3f to 103.8f, 5.5f to 100.2f,
            10.0f to 98.5f, 16.5f to 96.2f, 22.0f to 91.5f, 21.5f to 87.5f,
            13.0f to 80.3f, 8.1f to 77.5f, 15.0f to 74.0f, 21.0f to 72.5f,
            23.0f to 68.5f, 25.0f to 62.0f, 26.5f to 56.5f, 29.8f to 48.5f,
            25.5f to 51.5f, 22.5f to 59.8f, 17.0f to 54.0f, 12.6f to 43.5f,
            20.0f to 40.5f, 29.9f to 32.5f, 31.3f to 34.2f, 36.2f to 35.8f,
            36.8f to 27.5f, 40.5f to 26.5f, 41.2f to 29.0f, 44.5f to 29.0f,
            46.0f to 35.0f, 42.0f to 41.5f, 41.2f to 29.1f, 38.0f to 23.7f,
            37.0f to 21.8f, 40.5f to 19.5f, 45.5f to 13.8f, 40.0f to 18.4f,
            38.0f to 15.6f, 41.8f to 12.2f, 44.4f to 8.9f, 43.3f to 5.4f,
            41.4f to 2.2f, 36.7f to -4.4f
        ),
        // 8. Africa
        listOf(
            35.8f to -5.4f, 36.8f to 10.2f, 32.8f to 13.2f, 31.2f to 29.9f,
            30.0f to 32.5f, 22.0f to 37.0f, 15.5f to 40.0f, 11.9f to 51.2f,
            2.0f to 45.3f, -4.0f to 39.7f, -11.0f to 40.5f, -20.0f to 35.0f,
            -26.0f to 32.9f, -34.8f to 20.0f, -33.9f to 18.4f, -22.5f to 14.5f,
            -12.5f to 13.4f, -6.0f to 12.3f, 4.0f to 9.5f, 6.4f to 3.4f,
            4.8f to -7.0f, 14.7f to -17.5f, 21.0f to -17.0f, 30.0f to -9.6f
        ),
        // 9. Madagascar
        listOf(
            -12.0f to 49.3f, -16.0f to 50.2f, -25.2f to 47.0f, -25.0f to 44.0f, -15.5f to 46.2f
        ),
        // 10. Japan
        listOf(
            45.3f to 141.9f, 43.3f to 145.5f, 41.5f to 141.0f, 38.0f to 141.0f,
            35.5f to 140.8f, 33.5f to 135.8f, 31.2f to 130.6f, 34.0f to 130.8f,
            37.0f to 136.8f, 41.0f to 140.2f
        ),
        // 11. Taiwan & Philippines
        listOf(25.2f to 121.6f, 22.0f to 120.8f, 23.5f to 120.1f),
        listOf(18.5f to 122.0f, 14.0f to 122.5f, 7.0f to 126.3f, 6.8f to 122.0f, 14.5f to 120.2f),
        // 12. Maritime SE Asia (Sumatra, Java, Borneo, New Guinea)
        listOf(5.5f to 95.3f, 1.5f to 102.5f, -5.8f to 105.8f, -4.0f to 102.0f, 2.0f to 98.0f),
        listOf(-6.1f to 105.9f, -7.2f to 114.4f, -8.4f to 114.0f, -7.6f to 106.5f),
        listOf(6.9f to 117.0f, 1.0f to 118.8f, -3.5f to 116.0f, -2.5f to 110.2f, 2.0f to 109.5f),
        listOf(-1.5f to 131.0f, -2.5f to 141.0f, -10.5f to 150.5f, -8.5f to 143.0f, -5.0f to 136.0f),
        // 13. Australia & Tasmania
        listOf(
            -10.7f to 142.5f, -15.5f to 145.3f, -25.0f to 153.2f, -33.9f to 151.3f,
            -37.5f to 150.0f, -38.5f to 144.0f, -35.0f to 136.0f, -32.0f to 129.0f,
            -35.0f to 117.9f, -32.0f to 115.7f, -22.0f to 113.9f, -16.5f to 122.8f,
            -12.4f to 130.8f, -12.2f to 136.9f, -16.0f to 136.5f, -17.5f to 140.8f
        ),
        listOf(-40.8f to 145.0f, -41.0f to 148.3f, -43.4f to 147.2f, -43.0f to 145.5f),
        // 14. New Zealand
        listOf(-34.5f to 172.8f, -37.7f to 178.5f, -41.4f to 175.3f, -39.0f to 173.9f),
        listOf(-41.0f to 173.8f, -43.8f to 173.0f, -46.6f to 168.4f, -45.0f to 167.0f)
    )

    val REAL_CITIES: List<MapCity> = listOf(
        MapCity("Anchorage", 61.22f, -149.90f, CityFaction.ALLIED, LabelOffset.BOTTOM),
        MapCity("Cheyenne", 38.74f, -104.85f, CityFaction.ALLIED, LabelOffset.LEFT),
        MapCity("Ottawa", 45.42f, -75.70f, CityFaction.ALLIED, LabelOffset.TOP),
        MapCity("Washington", 38.90f, -77.04f, CityFaction.ALLIED, LabelOffset.RIGHT),
        MapCity("Bogota", 4.71f, -74.07f, CityFaction.ALLIED, LabelOffset.LEFT),
        MapCity("Brasilia", -15.79f, -47.88f, CityFaction.ALLIED, LabelOffset.RIGHT),
        MapCity("Buenos Aires", -34.60f, -58.38f, CityFaction.ALLIED, LabelOffset.RIGHT),
        MapCity("Nuuk", 64.18f, -51.72f, CityFaction.ALLIED, LabelOffset.LEFT),
        MapCity("Reykjavik", 64.15f, -21.94f, CityFaction.ALLIED, LabelOffset.RIGHT),
        MapCity("London", 51.51f, -0.13f, CityFaction.ALLIED, LabelOffset.LEFT),
        MapCity("Paris", 48.86f, 2.35f, CityFaction.ALLIED, LabelOffset.BOTTOM),
        MapCity("Moscow", 55.76f, 37.62f, CityFaction.ADVERSARY, LabelOffset.TOP),
        MapCity("Cairo", 30.04f, 31.24f, CityFaction.ALLIED, LabelOffset.LEFT),
        MapCity("Riyadh", 24.71f, 46.68f, CityFaction.ADVERSARY, LabelOffset.RIGHT),
        MapCity("Nairobi", -1.29f, 36.82f, CityFaction.ALLIED, LabelOffset.RIGHT),
        MapCity("Cape Town", -33.92f, 18.42f, CityFaction.ALLIED, LabelOffset.RIGHT),
        MapCity("Novosibirsk", 55.01f, 82.93f, CityFaction.ADVERSARY, LabelOffset.TOP),
        MapCity("New Delhi", 28.61f, 77.21f, CityFaction.ALLIED, LabelOffset.BOTTOM),
        MapCity("Beijing", 39.90f, 116.40f, CityFaction.ADVERSARY, LabelOffset.LEFT),
        MapCity("Singapore", 1.35f, 103.82f, CityFaction.ALLIED, LabelOffset.LEFT),
        MapCity("Vladivostok", 43.12f, 131.89f, CityFaction.ADVERSARY, LabelOffset.TOP),
        MapCity("Tokyo", 35.68f, 139.69f, CityFaction.ALLIED, LabelOffset.RIGHT),
        MapCity("Perth", -31.95f, 115.86f, CityFaction.ALLIED, LabelOffset.LEFT),
        MapCity("Sydney", -33.87f, 151.21f, CityFaction.ALLIED, LabelOffset.RIGHT)
    )

    val REGION_LABELS: List<RegionLabel> = listOf(
        RegionLabel("N. AMERICA", 50f, -103f),
        RegionLabel("S. AMERICA", -14f, -60f),
        RegionLabel("EUROPE", 51f, 15f),
        RegionLabel("AFRICA", 8f, 21f),
        RegionLabel("ASIA", 56f, 95f),
        RegionLabel("AUSTRALIA", -25f, 134f),
        RegionLabel("N. PACIFIC", 26f, -152f, isOcean = true),
        RegionLabel("N. ATLANTIC", 31f, -40f, isOcean = true),
        RegionLabel("INDIAN OCEAN", -18f, 78f, isOcean = true)
    )

    fun citiesInSector(sectorIndex: Int): List<MapCity> =
        REAL_CITIES.filter { it.sectorIndex == sectorIndex }
}
