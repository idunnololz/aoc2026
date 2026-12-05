import utils.readFile

fun main() {
    println("part1: ${part1()}")
    println("part2: ${part2()}")
    println("part2: ${part2Golf()}")
}

private fun part1(): String =
    readFile("day5.txt")
        .parse()
        .getPossibleValues()
        .sum()
        .toString()

private fun part2(): String =
    readFile("day5.txt")
        .parse()
        .getPossibleValues2()
        .sum()
        .toString()

/**
 * Notes for myself
 *
 * state = 0xAAAA BBBB
 * A => ops counter
 * B => current value
 */
private fun part2Golf(): String =
    readFile("day5.txt")
        .filter { it != '[' && it != ']' && it != '-' }
        .split(" ")
        .map {
            when (it[0]) {
                'o' -> 0x100
                'b' -> 0x200
                '/' -> 0x300 + (it[1] - '0')
                '*' -> 0x400 + (it[1] - '0')
                else ->
                    if (it.getOrNull(1) == '>') {
                        0x500 + 0x10 * (it[0] - '0') + (it[2] - '0')
                    } else {
                        it[0] - '0'
                    }
            }
        }
        .let { ops ->
            generateSequence(setOf(0)) { t ->
                t.flatMap { s ->
                    ops.map { o ->
                        var c = s and 0xFFFF
                        val d = c
                        when (o and 0xF00 shr 8) {
                            5 -> c = c.toString().replace('0' + (o shr 4 and 0xF), '0' + (o and 0xF)).toInt()
                            2 -> c /= 10
                            3 -> c /= (o and 0xF)
                            0 -> c = c * 10 + (o and 0xF)
                            4 -> c *= (o and 0xF)
                            1 -> {
                                var rm = c
                                c = 0
                                var m = 1
                                while (rm != 0) {
                                    c += rm % 8 * m
                                    rm /= 8
                                    m *= 10
                                }
                            }
                        }
                        if (c >= 10000) d else c
                    }
                }.toSet().takeIf { t != it }
            }.last()
        }
        .sum()
        .toString()

data class FancyMicrowave(val possibleOperations: List<Operation>)

sealed interface Operation {
    data class Insert(val digit: Int) : Operation
    data class Multiply(val digit: Int) : Operation
    data class Divide(val digit: Int) : Operation
    data class Convert(val from: Int, val to: Int) : Operation
    data object ToOct : Operation
    data object Delete : Operation
}

class EvaluationState(
    val numOperationsApplied: Int = 0,
    val currentValue: Int = 0,
    val appliedOperations: List<Operation> = listOf(),
)

sealed interface ParserState {
    data object Start : ParserState
    data object OpenParen : ParserState
    data class Number(val value: Int, val operationChar: Char?, val otherValue: Int?) : ParserState
    data object OctO : ParserState
    data object OctC : ParserState
    data object OctT : ParserState
    data object BackspaceB : ParserState
    data object BackspaceK : ParserState
    data object BackspaceS : ParserState
    data object BackspaceP : ParserState
}

private fun FancyMicrowave.getPossibleValues2(): List<Int> {
    var states = listOf(EvaluationState())
    val seen = mutableSetOf<Int>()

    while (true) {
        val numSeen = seen.size
        val newStates = mutableListOf<EvaluationState>()

        for (s in states) {
            for (o in possibleOperations) {
                var currentValue = s.currentValue
                when (o) {
                    is Operation.Convert ->
                        currentValue =
                            currentValue.toString().replace(o.from.toString(), o.to.toString())
                                .toInt()

                    Operation.Delete ->
                        currentValue /= 10

                    is Operation.Divide ->
                        currentValue /= o.digit

                    is Operation.Insert ->
                        currentValue = (currentValue.toString() + o.digit.toString()).toInt()

                    is Operation.Multiply ->
                        currentValue *= o.digit

                    Operation.ToOct -> {
                        var remaining = currentValue
                        var result = 0
                        var multiplier = 1
                        while (remaining != 0) {
                            result += remaining % 8 * multiplier
                            remaining /= 8
                            multiplier *= 10
                        }
                        currentValue = result
                    }
                }
                if (currentValue >= 10_000) {
                    currentValue = s.currentValue
                }
                if (seen.add(currentValue)) {
                    newStates += EvaluationState(
                        numOperationsApplied = s.numOperationsApplied + 1,
                        currentValue = currentValue,
                        appliedOperations = s.appliedOperations + o
                    )
                }
            }
        }

        states = newStates

        if (seen.size == numSeen) {
            break
        }
    }
    return seen.toList()
}

private fun FancyMicrowave.getPossibleValues(): List<Int> {
    var states = listOf(EvaluationState())

    while (states.first().numOperationsApplied != 3) {
        val newStates = mutableListOf<EvaluationState>()

        for (s in states) {
            for (o in possibleOperations) {
                var currentValue = s.currentValue
                when (o) {
                    is Operation.Convert ->
                        currentValue =
                            currentValue.toString().replace(o.from.toString(), o.to.toString())
                                .toInt()

                    Operation.Delete ->
                        currentValue /= 10

                    is Operation.Divide ->
                        currentValue /= o.digit

                    is Operation.Insert ->
                        currentValue = (currentValue.toString() + o.digit.toString()).toInt()

                    is Operation.Multiply ->
                        currentValue *= o.digit

                    Operation.ToOct -> {
                        var remaining = currentValue
                        var result = 0
                        var multiplier = 1
                        while (remaining != 0) {
                            result += remaining % 8 * multiplier
                            remaining /= 8
                            multiplier *= 10
                        }
                        currentValue = result
                    }
                }
                newStates += EvaluationState(
                    numOperationsApplied = s.numOperationsApplied + 1,
                    currentValue = currentValue,
                    appliedOperations = s.appliedOperations + o
                )
            }
        }

        states = newStates
    }

    return states.map { it.currentValue }.distinct()
}

private fun String.parse(): FancyMicrowave {
    var currentState: ParserState = ParserState.Start
    val operations = mutableListOf<Operation>()
    for (c in this) {
        if (c.isWhitespace()) continue

        when (currentState) {
            ParserState.Start ->
                if (c == '[') {
                    currentState = ParserState.OpenParen
                } else {
                    throwParserError(currentState, c)
                }
            ParserState.OpenParen ->
                when {
                    c in '0'..'9' -> currentState = ParserState.Number(c - '0', null, null)
                    c == '*' -> currentState = ParserState.Number(0, '*', null)
                    c == '/' -> currentState = ParserState.Number(0, '/', null)
                    c == 'o' -> currentState = ParserState.OctO
                    c == 'b' -> currentState = ParserState.BackspaceB
                    else -> throwParserError(currentState, c)
                }
            is ParserState.Number ->
                when (c) {
                    in '0'..'9' ->
                        currentState = currentState.copy(value = currentState.value * 10 + (c - '0'))
                    '-' ->
                        currentState = currentState.copy(operationChar = '-')
                    '>' -> {
                        require(currentState.operationChar == '-')
                        currentState = currentState.copy(value = 0, operationChar = '>', otherValue = currentState.value)
                    }

                    ']' -> {
                        when (currentState.operationChar) {
                            null -> operations += Operation.Insert(currentState.value)
                            '*' -> operations += Operation.Multiply(currentState.value)
                            '/' -> operations += Operation.Divide(currentState.value)
                            '>' -> operations += Operation.Convert(requireNotNull(currentState.otherValue), currentState.value)
                            else -> throwParserError(currentState, c)
                        }
                        currentState = ParserState.Start
                    }
                }
            ParserState.OctO ->
                if (c == 'c') {
                    currentState = ParserState.OctC
                } else {
                    throwParserError(currentState, c)
                }
            ParserState.OctC ->
                if (c == 't') {
                    currentState = ParserState.OctT
                } else {
                    throwParserError(currentState, c)
                }
            ParserState.OctT ->
                if (c == ']') {
                    operations += Operation.ToOct
                    currentState = ParserState.Start
                } else {
                    throwParserError(currentState, c)
                }
            ParserState.BackspaceB ->
                if (c == 'k') {
                    currentState = ParserState.BackspaceK
                } else {
                    throwParserError(currentState, c)
                }
            ParserState.BackspaceK ->
                if (c == 's') {
                    currentState = ParserState.BackspaceS
                } else {
                    throwParserError(currentState, c)
                }
            ParserState.BackspaceS ->
                if (c == 'p') {
                    currentState = ParserState.BackspaceP
                } else {
                    throwParserError(currentState, c)
                }
            ParserState.BackspaceP ->
                if (c == ']') {
                    operations += Operation.Delete
                    currentState = ParserState.Start
                } else {
                    throwParserError(currentState, c)
                }
        }
    }

    return FancyMicrowave(operations)
}

private fun throwParserError(state: ParserState, nextChar: Char) {
    error("Unexpected character '${nextChar}' in state ${state}")
}