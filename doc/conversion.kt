import java.io.File
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

fun dmToDd(degrees: Int, minutes: Double): Double {
    return degrees + minutes / 60.0
}

fun parseLine(line: String): Triple<String, Double, Double>? {
    val pattern = Regex("""(\d+)\s+([NS])\s+(\d+)°(\d+\.\d+)′\s+([EW])\s+(\d+)°(\d+\.\d+)′""")
    val match = pattern.matchEntire(line.trim())
    if (match == null) return null

    val pointNum = match.groupValues[1]
    val latDir = match.groupValues[2]
    val latDeg = match.groupValues[3].toInt()
    val latMin = match.groupValues[4].toDouble()
    val lonDir = match.groupValues[5]
    val lonDeg = match.groupValues[6].toInt()
    val lonMin = match.groupValues[7].toDouble()

    var lat = dmToDd(latDeg, latMin)
    var lon = dmToDd(lonDeg, lonMin)
    if (latDir == "S") lat = -lat
    if (lonDir == "W") lon = -lon

    return Triple(pointNum, lat, lon)
}

fun createGpx(points: List<Triple<String, Double, Double>>): String {
    val header = """<?xml version="1.0" encoding="UTF-8" standalone="no" ?>
<gpx version="1.1" creator="KotlinGPXGenerator" xmlns="http://www.topografix.com/GPX/1/1">
"""
    val wpts = buildString {
        points.forEachIndexed { i, (num, lat, lon) ->
            append("  <wpt lat=\"%.6f\" lon=\"%.6f\">\n".format(lat, lon))
            append("    <name>$num</name>\n")
            append("    <desc>Point $num</desc>\n")
            append("    <type>${if (i == 0) "Start" else "Waypoint"}</type>\n")
            append("  </wpt>\n")
        }
    }
    val rtepts = buildString {
        points.forEach { (num, lat, lon) ->
            append("    <rtept lat=\"%.6f\" lon=\"%.6f\"><name>$num</name></rtept>\n".format(lat, lon))
        }
    }
    val route = "  <rte>\n$rtepts  </rte>\n"
    val footer = "</gpx>\n"
    return header + wpts + route + footer
}

fun main() {
    println("Paste block of points (multiple lines) and finish with an empty line.")
    println("Example: 01 N 60°08.910′ E 030°34.915′")
    println("After pasting, press Enter on an empty line.")

    val lines = mutableListOf<String>()
    while (true) {
        val line = readLine() ?: break
        if (line.isEmpty()) break
        lines.add(line)
    }

    val points = lines.mapNotNull { parseLine(it) }
    lines.filter { parseLine(it) == null }.forEach { println("Incorrect format: $it") }

    if (points.isEmpty()) {
        println("No valid points to generate GPX.")
        return
    }

    val gpxText = createGpx(points)
    val now = LocalDateTime.now()
    val filename = now.format(DateTimeFormatter.ofPattern("route_dd-MM-yyyy_HH-mm.gpx"))
    File(filename).writeText(gpxText, Charsets.UTF_8)
    println("GPX file created: $filename")
}