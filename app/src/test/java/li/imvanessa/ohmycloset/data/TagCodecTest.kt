package li.imvanessa.ohmycloset.data

import org.junit.Assert.assertEquals
import org.junit.Test

class TagCodecTest {
    @Test
    fun encodesSortedDistinctTags() {
        assertEquals("Blue|White", TagCodec.encode(setOf("White", "Blue", "White")))
    }

    @Test
    fun decodesBlankAsEmptySet() {
        assertEquals(emptySet<String>(), TagCodec.decode(""))
    }

    @Test
    fun trimsAndDropsBlankTags() {
        assertEquals(setOf("Blue", "White"), TagCodec.decode(" Blue | | White "))
    }

    @Test
    fun roundTripsTagsContainingDelimiter() {
        val tags = setOf("work|travel")

        assertEquals(tags, TagCodec.decode(TagCodec.encode(tags)))
    }
}
