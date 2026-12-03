package utils

fun readFile(fileName: String): String =
    checkNotNull(Useless::class.java.getResource("/inputs/$fileName")) {
        "Unable to read file: $fileName"
    }.readText()

private object Useless