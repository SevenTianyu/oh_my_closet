package li.imvanessa.ohmycloset.data

import org.junit.Assert.assertEquals
import org.junit.Test

class TagCodecTest {
    @Test
    fun encodesSortedDistinctTags() {
        assertEquals("白色|蓝色", TagCodec.encode(setOf("白色", "蓝色", "白色")))
    }

    @Test
    fun decodesBlankAsEmptySet() {
        assertEquals(emptySet<String>(), TagCodec.decode(""))
    }

    @Test
    fun trimsAndDropsBlankTags() {
        assertEquals(setOf("蓝色", "白色"), TagCodec.decode(" 蓝色 | | 白色 "))
    }

    @Test
    fun roundTripsTagsContainingDelimiter() {
        val tags = setOf("work|travel")

        assertEquals(tags, TagCodec.decode(TagCodec.encode(tags)))
    }
}
