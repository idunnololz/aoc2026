import utils.readFile

fun main() {
    val counts = mutableMapOf<Int, Int>()
    readFile("day1.txt").lines()
        .asSequence()
        .mapNotNull { it.toIntOrNull() }
        .forEach {
            counts[it] = (counts[it] ?: 0) + 1
        }
    println(counts.entries.sortedByDescending { it.value }.take(3).fold(1) { a, entry -> a * entry.key })
}
