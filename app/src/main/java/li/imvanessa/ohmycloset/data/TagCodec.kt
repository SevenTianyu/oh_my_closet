package li.imvanessa.ohmycloset.data

object TagCodec {
    private const val delimiter = '|'
    private const val escape = '\\'

    fun encode(values: Set<String>): String =
        values.map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinct()
            .sorted()
            .joinToString(delimiter.toString()) { it.escapeTag() }

    fun decode(value: String): Set<String> =
        value.splitEscaped()
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .toSet()

    private fun String.escapeTag(): String =
        buildString {
            for (character in this@escapeTag) {
                if (character == delimiter || character == escape) {
                    append(escape)
                }
                append(character)
            }
        }

    private fun String.splitEscaped(): List<String> {
        val tags = mutableListOf<String>()
        val current = StringBuilder()
        var escaped = false

        for (character in this) {
            when {
                escaped -> {
                    if (character == delimiter || character == escape) {
                        current.append(character)
                    } else {
                        current.append(escape)
                        current.append(character)
                    }
                    escaped = false
                }
                character == escape -> escaped = true
                character == delimiter -> {
                    tags += current.toString()
                    current.clear()
                }
                else -> current.append(character)
            }
        }

        if (escaped) {
            current.append(escape)
        }
        tags += current.toString()

        return tags
    }
}
