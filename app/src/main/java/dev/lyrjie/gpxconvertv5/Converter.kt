package dev.lyrjie.gpxconvertv5

import java.util.Locale

class Converter {
    fun convert(input: List<String>): String {
        val points = input.mapNotNull { parsePoint(it) }

        val output = buildString {
            append("""<?xml version="1.0" encoding="UTF-8" standalone="no" ?>""")
            append("\n<gpx version=\"1.1\" creator=\"KotlinGPXGenerator\" xmlns=\"http://www.topografix.com/GPX/1/1\">\n")
            points.forEachIndexed { i, point ->
                append(
                    "  <wpt lat=\"%.6f\" lon=\"%.6f\">\n".format(
                        Locale.US,
                        point.latitude,
                        point.longitude
                    )
                )
                append("    <name>${point.number}</name>\n")
                append("    <desc>Point ${point.number}</desc>\n")
                append("    <type>${if (i == 0) "Start" else "Waypoint"}</type>\n")
                append("  </wpt>\n")
            }
            append("  <rte>\n")
            points.forEach { point ->
                append(
                    "    <rtept lat=\"%.6f\" lon=\"%.6f\"><name>${point.number}</name></rtept>\n".format(
                        Locale.US,
                        point.latitude,
                        point.longitude
                    )
                )
            }
            append("  </rte>\n")
            append("</gpx>\n")
        }

        return output
    }

    private fun parsePoint(line: String): Point? {
        val match = POINT_REGEX.matchEntire(line.trim()) ?: return null
        val (number, latDir, latDegStr, latMinStr, lonDir, lonDegStr, lonMinStr) = match.destructured
        val latDeg = latDegStr.toIntOrNull() ?: return null
        val latMin = latMinStr.toDoubleOrNull() ?: return null
        val lonDeg = lonDegStr.toIntOrNull() ?: return null
        val lonMin = lonMinStr.toDoubleOrNull() ?: return null
        var latitude = latDeg + latMin / 60.0
        var longitude = lonDeg + lonMin / 60.0

        if (latDir == "S") latitude = -latitude
        if (lonDir == "W") longitude = -longitude

        return Point(number, latitude, longitude)
    }

    private data class Point(
        val number: String,
        val latitude: Double,
        val longitude: Double,
    )

    private companion object {
        private val POINT_REGEX =
            Regex("""(\d+)\s+([NS])\s+(\d+)°(\d+\.\d+)′\s+([EW])\s+(\d+)°(\d+\.\d+)′""")
    }
}