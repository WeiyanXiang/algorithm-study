package ai;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import org.junit.Test;

public class TextChunkerTest {

    @Test
    public void neighbouringChunksOverlap() {
        assertEquals(Arrays.asList("a b c", "c d e", "e f"), new TextChunker(3, 1).chunk("a b c d e f"));
    }

    @Test
    public void stopsWhenTheLastWordIsCovered() {
        assertEquals(Arrays.asList("a b c", "c d e"), new TextChunker(3, 1).chunk("a b c d e"));
    }

    @Test
    public void shortOrEmptyText() {
        assertEquals(Arrays.asList("a b"), new TextChunker(3, 1).chunk(" a  b "));
        assertTrue(new TextChunker(3, 1).chunk("  ").isEmpty());
    }

    @Test(expected = IllegalArgumentException.class)
    public void overlapMustBeSmallerThanSize() {
        new TextChunker(3, 3);
    }
}
