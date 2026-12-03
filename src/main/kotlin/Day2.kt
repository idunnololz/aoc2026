import utils.readFile

fun main() {
    println("part1: ${part1()}")
    println("part2: ${part2()}")
}

private fun part1(): String {
    var currentIndex = 0
    var travelled = 0
    readFile("day2.txt")
        .forEach {
            val nextIndex = when (it) {
                'r' -> 0
                'o' -> 1
                'y' -> 2
                'g' -> 3
                'b' -> 4
                'v' -> 5
                else -> return@forEach
            }
            if (nextIndex - currentIndex > 0) {
                travelled += nextIndex - currentIndex
            } else {
                travelled += 6 - (currentIndex - nextIndex)
            }

            currentIndex = nextIndex
        }

    return travelled.toString()
}

private fun part2(): String {
    val counts = mutableMapOf<Int, Int>()
    readFile("day2.txt")
        .forEach {
            val nextIndex = when (it) {
                'r' -> 6
                'o' -> 1
                'y' -> 2
                'g' -> 3
                'b' -> 4
                'v' -> 5
                else -> return@forEach
            }
            counts[nextIndex] = (counts[nextIndex] ?: 0) + 1
        }

    var currentIndex = 0
    var travelled = 0
    counts.keys.sortedByDescending { it }
        .forEach {
            val nextIndex = if (it == 6) 0 else it
            if (nextIndex - currentIndex > 0) {
                travelled += nextIndex - currentIndex
            } else {
                travelled += 6 - (currentIndex - nextIndex)
            }

            currentIndex = nextIndex
        }

    travelled += counts.values
        .sumOf { (it - 1) * 6 }

    return travelled.toString()
}