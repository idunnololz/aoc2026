import utils.readFile

fun main() {
    println("part1: ${part1()}")
    println("part2: ${part2()}")
}

private fun part1(): String = doPart(sortDescending = true)


private fun part2(): String = doPart(sortDescending = false)

private fun doPart(sortDescending: Boolean): String {
    val counts = mutableMapOf<Int, Int>()
    readFile("day1.txt")
        .lines()
        .asSequence()
        .mapNotNull { it.toIntOrNull() }
        .forEach {
            counts[it] = (counts[it] ?: 0) + 1
        }
    return counts
        .entries
        .let {
            if (sortDescending) {
                it.sortedByDescending { it.value }
            } else {
                it.sortedBy { it.value }
            }
        }
        .take(3)
        .fold(1) { a, entry -> a * entry.key }
        .toString()
}