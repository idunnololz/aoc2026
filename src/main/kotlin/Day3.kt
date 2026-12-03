import utils.readFile
import kotlin.collections.getOrNull

fun main() {
    println("part1: ${part1()}")
    println("part2: ${part2()}")
}

class Map(
    val trees: List<Position>,
    val bitmap: Array<Array<Boolean>>,
) {
    fun isTreeAt(x: Int, y: Int) =
        bitmap.getOrNull(x)?.getOrNull(y) ?: false
}

data class Position(
    val x: Int,
    val y: Int,
)

private fun part1(): String {
    val map = loadMap()
    var squares = 0

    for (tree in map.trees) {
        val possibleTopRightCorners = finePossibleTopRightCorners(map.trees, tree.x, tree.y)

        for (possibleTopRightCorner in possibleTopRightCorners) {
            val squareWidth = possibleTopRightCorner.x - tree.x
            val bottomLeftX = tree.x
            val bottomLeftY = tree.y + squareWidth
            val bottomRightX = tree.x + squareWidth
            val bottomRightY = tree.y + squareWidth

            if (map.isTreeAt(bottomLeftX, bottomLeftY) && map.isTreeAt(bottomRightX, bottomRightY)) {
                squares++
            }
        }
    }
    return squares.toString()
}

private fun part2(): String {
    val map = loadMap()
    var squares = 0

    for (tree in map.trees) {
        val possibleTopRightCorners = finePossibleTopRightCorners2(map.trees, tree.x, tree.y)

        for (possibleTopRightCorner in possibleTopRightCorners) {
            val dx = possibleTopRightCorner.x - tree.x
            val dy = possibleTopRightCorner.y - tree.y
            val bottomLeftX = tree.x - dy
            val bottomLeftY = tree.y + dx
            val bottomRightX = possibleTopRightCorner.x - dy
            val bottomRightY = possibleTopRightCorner.y + dx

            if (map.isTreeAt(bottomLeftX, bottomLeftY) && map.isTreeAt(bottomRightX, bottomRightY)) {
                squares++
            }
        }
    }
    return squares.toString()
}

private fun finePossibleTopRightCorners(trees: List<Position>, x: Int, y: Int): List<Position> {
    return trees.filter { it.y == y && it.x > x }
}


private fun finePossibleTopRightCorners2(trees: List<Position>, x: Int, y: Int): List<Position> {
    return trees.filter { it.y >= y && it.x > x && !(it.x == x && it.y == y) }
}

private fun loadMap(): Map {
    val lines = readFile("day3.txt")
        .lines()
    val trees = mutableListOf<Position>()

    val w = lines.first().length
    val h = lines.size

    val bitmap = Array(w) { Array<Boolean>(h) { false } }

    var y = 0
    var x = 0

    for (line in lines) {
        x = 0
        for (c in line) {
            if (c == '#') {
                trees += Position(x, y)
                bitmap[x][y] = true
            }
            x++
        }
        y++
    }

    return Map(
        trees = trees,
        bitmap = bitmap
    )
}