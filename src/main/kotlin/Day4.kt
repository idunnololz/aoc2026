import utils.readFile

fun main() {
    println("part1: ${part1()}")
    println("part2: ${part2()}")
    println("part2 golf: ${part2golf()}")
}

private fun part1(): String =
    readFile("day4.txt")
        .lines()
        .sumOf { line -> calculateShortestPossibleSegmentationLength(line) }
        .toString()

private fun part2(): String =
    readFile("day4.txt")
        .lines()
        .joinToString(separator = "")
        .let { line ->
            calculateShortestPossibleSegmentationLength(line)
        }
        .toString()

private fun part2golf(): String =
    readFile("day4.txt")
        .lines()
        .joinToString(separator = "")
        .let { b ->
            (1..b.length)
                .firstNotNullOf {
                    it.takeIf { sl ->
                        (0 until sl)
                            .map { (it until b.length step sl).map { b[it] } }
                            .all { it.distinct().filter { it != '?' }.size <= 1 }
                    }
                }
        }
        .toString()

/**
 * @return true if segmentation length is valid
 */
private fun checkIfSegmentLengthIsValid(barcode: String, segmentLength: Int): Boolean {
    val chunks = barcode.chunked(segmentLength)
    for (i in 0 until segmentLength) {
        var charToMatch = '?'
        for (chunk in chunks) {
            val c = chunk.getOrNull(i) ?: continue
            if (c == charToMatch) continue
            if (c == '?') continue

            if (charToMatch == '?') {
                charToMatch = c
            } else {
                return false
            }
        }
    }

    return true
}

private fun calculateShortestPossibleSegmentationLength(barcode: String): Int {
    for (segmentLength in 1..barcode.length) {
        if (checkIfSegmentLengthIsValid(barcode, segmentLength)) {
            return segmentLength
        }
    }
    return barcode.length
}

/**
 * [updatePattern] and [generateAllPossibleSegmentationsIntermediate] were my solutions to part1
 * before I found the more optimal solution...
 */
private fun updatePattern(
    completeSegments: List<String>,
    currentSegment: String,
    rest: String,
    pattern: Array<Char>,
    nextChar: Char,
    segmentLength: Int,
): List<List<String>> {
    // check if the segment we are generating still fits the pattern
    val newSegment = currentSegment + nextChar
    val patternCharAtIndex = pattern.getOrNull(newSegment.length - 1)

    if (patternCharAtIndex != null && patternCharAtIndex != '?' && nextChar != '?' && patternCharAtIndex != nextChar) {
        return listOf()
    }
    val newPattern = if (patternCharAtIndex == null) {
        pattern + nextChar
    } else if (nextChar != '?' && patternCharAtIndex == '?') {
        pattern.copyOf().apply {
            this[newSegment.length - 1] = nextChar
        }
    } else {
        pattern
    }
    return generateAllPossibleSegmentationsIntermediate(
        completeSegments = completeSegments,
        currentSegment = newSegment,
        rest = rest,
        pattern = newPattern,
        segmentLength = segmentLength,
    )
}

private fun generateAllPossibleSegmentationsIntermediate(
    completeSegments: List<String>,
    currentSegment: String,
    rest: String,
    pattern: Array<Char>,
    segmentLength: Int,
): List<List<String>> {
    if (currentSegment.length > segmentLength) return listOf()
    if (rest.isEmpty()) return listOf(completeSegments + currentSegment)

    val nextChar = rest.first()
    val newRest = rest.drop(1)

    if (currentSegment.length == segmentLength) {
        return updatePattern(
            completeSegments = completeSegments + currentSegment,
            currentSegment = "",
            rest = newRest,
            pattern = pattern,
            nextChar = nextChar,
            segmentLength = segmentLength,
        )
    }

    return updatePattern(
        completeSegments = completeSegments,
        currentSegment = currentSegment,
        rest = newRest,
        pattern = pattern,
        nextChar = nextChar,
        segmentLength = segmentLength,
    )
}