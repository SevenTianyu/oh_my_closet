package li.imvanessa.ohmycloset.data

object TagCodec {
    fun encode(values: Set<String>): String =
        values.map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinct()
            .sorted()
            .joinToString("|")

    fun decode(value: String): Set<String> =
        value.split("|")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .toSet()
}
