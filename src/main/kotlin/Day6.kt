import utils.readFile

fun main() {
    println("part1: ${part1()}")
    println("part2: ${part2()}")
}

private fun part1(): String =
    readFile("day6.txt")
        .parseLightConnections()
        .getCenter()
        .toString()

private fun part2(): String =
    readFile("day6.txt")
        .parseLightConnections()
        .getCoordsOfLightId2026()
        .toString()

private fun String.parseLightConnections(): MutableMap<Int, MutableSet<Int>> {
    val lightConnections = mutableMapOf<Int, MutableSet<Int>>()
    this.lines().forEach {
        if (it.isEmpty()) return@forEach

        val (lightStr, connectionsString) = it.split("-")
        val connectionIds = connectionsString.split(",").map { it.toInt() }
        val lightId = lightStr.toInt()

        lightConnections.getOrPut(lightId) { mutableSetOf() }.addAll(connectionIds)
        connectionIds.forEach {
            lightConnections.getOrPut(it) { mutableSetOf() }.add(lightId)
        }
    }
    return lightConnections
}

private fun MutableMap<Int, MutableSet<Int>>.getCoordsOfLightId2026(): Pair<Int, Int> {
    val lightConnections = this
    val perimeter = lightConnections.entries.filter { it.value.size < 4 }.size
    val width = perimeter / 4 + 1

    val grid = Array(width) { IntArray(width) }

    val expectedCoord1 = 47 to 30
    val expectedCoord2 = 29 to 59
    val expectedCoord3 = 56 to 35

    val cornerIds = lightConnections.entries.filter { it.value.size == 2 }.map { it.key }
    var x = 0
    var y = 0
    for (cornerId in cornerIds) {
        grid[x][y] = cornerId

        for (possibleNextLightId in lightConnections[cornerId]!!) {
            x++

            // layout the rest (should be deterministic)
            val laidOutIds = mutableSetOf<Int>(cornerId, possibleNextLightId)
            var loopStartLightId = possibleNextLightId
            val idToCoords = mutableMapOf<Int, Pair<Int, Int>>()

            createGridLayout(lightConnections, grid, laidOutIds, loopStartLightId, idToCoords)

            // check if we created the right grid!

            if (idToCoords[2]!!.first - idToCoords[1]!!.first == expectedCoord2.first - expectedCoord1.first &&
                idToCoords[2]!!.second - idToCoords[1]!!.second == expectedCoord2.second - expectedCoord1.second &&
                idToCoords[3]!!.first - idToCoords[1]!!.first == expectedCoord3.first - expectedCoord1.first &&
                idToCoords[3]!!.second - idToCoords[1]!!.second == expectedCoord3.second - expectedCoord1.second) {

                val dx = expectedCoord1.first - idToCoords[1]!!.first
                val dy = expectedCoord1.second - idToCoords[1]!!.second

                return (idToCoords[2026]!!.first + dx) to (idToCoords[2026]!!.second + dy)
            }
        }
    }

    return 0 to 0
}

private fun createGridLayout(
    lightConnections: MutableMap<Int, MutableSet<Int>>,
    grid: Array<IntArray>,
    laidOutIds: MutableSet<Int>,
    startId: Int,
    idToCoords: MutableMap<Int, Pair<Int, Int>>
) {
    var x = 1
    var y = 0
    var loopStartLightId = startId
    var firstLoop = true

    while (true) {
        val perimeterIdsThisLoop = if (firstLoop) {
            firstLoop = false
            lightConnections.entries.filter {
                it.value.size < 4
            }.map { it.key }.toSet()
        } else {
            lightConnections.entries.filter {
                (it.value - laidOutIds).size < 4
            }.map { it.key }.toSet()
        }
        var curNode: Int? = loopStartLightId
        var direction = 0 // 0 = right, 1 = down, 2 = left, 3 = up
        while (curNode != null) {
//            println("Laying oot ${curNode} pos: ${x}, ${y}")
            grid[x][y] = curNode
            idToCoords[curNode] = x to y
            laidOutIds.add(curNode)

            val isCorner = lightConnections[curNode]!!.filter { !laidOutIds.contains(it) }.size == 1
            if (isCorner) {
                direction++ // we need to turn the corner.
            }

            when (direction) {
                0 -> x++
                1 -> y++
                2 -> x--
                3 -> y--
            }
            var nextNodeChoices = lightConnections[curNode]!!.filter {
                perimeterIdsThisLoop.contains(it) && !laidOutIds.contains(it)
            }

            if (nextNodeChoices.size == 2) {
                // this happens when we layout the first corner. There isn't actually any ambiguity
                // since one of the next lights should have a certain neighbour
                nextNodeChoices = nextNodeChoices.filter { lightConnections[it]!!.contains(grid[x][y - 1]) }
            }

            require(nextNodeChoices.size <= 1)

            if (nextNodeChoices.isEmpty()) {
                val loopStartLightIdChoices =
                    lightConnections[curNode]!!.filter { !laidOutIds.contains(it) }
                if (loopStartLightIdChoices.size == 0) {
                    return
                }
                require(loopStartLightIdChoices.size == 1)
                loopStartLightId = loopStartLightIdChoices.first()
                x++
                break
            }

            curNode = nextNodeChoices.first()
        }
    }
}

private fun MutableMap<Int, MutableSet<Int>>.getCenter(): Int {
    val lightConnections = this
    fun deleteOuter() {
        val toDelete = lightConnections.entries.filter { it.value.size < 4 }
        toDelete.forEach { (toRemoveLightId, toRemoveLightConnections) ->
            lightConnections.remove(toRemoveLightId)
            toRemoveLightConnections.forEach {
                lightConnections[it]?.remove(toRemoveLightId)
            }
        }
    }

    while (lightConnections.size > 1) {
        println("deleting outer... ${lightConnections.size} left")
        val old = lightConnections.size
        deleteOuter()
        require(lightConnections.size != old)
    }

    return lightConnections.keys.first()
}