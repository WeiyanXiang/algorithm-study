package ai;

import static org.junit.Assert.assertEquals;

import java.util.List;
import org.junit.Test;

public class RankFusionTest {

    @Test
    public void aDocumentFoundByBothSearchesWins() {
        List<String> keyword = List.of("error-codes", "limits");
        List<String> vector = List.of("faq", "limits");
        assertEquals(List.of("limits", "error-codes", "faq"), RankFusion.fuse(List.of(keyword, vector)));
    }

    @Test
    public void oneRankingKeepsItsOrder() {
        assertEquals(List.of("c", "a", "b"), RankFusion.fuse(List.of(List.of("c", "a", "b"), List.of())));
    }
}
