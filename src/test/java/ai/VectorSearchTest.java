package ai;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.List;
import org.junit.Before;
import org.junit.Test;

public class VectorSearchTest {
    private static final String LIMIT = "An order is rejected when it is over the trading limit";
    private static final String SETTLE = "A trade settles two days after the trade date";
    private static final String BOOK = "The order book sorts each order by price and then by time";
    private static final List<String> DOCS = Arrays.asList(LIMIT, SETTLE, BOOK);

    private VectorSearch search;

    @Before
    public void setUp() {
        search = new VectorSearch(new TfIdfEmbedder(DOCS));
        DOCS.forEach(search::add);
    }

    @Test
    public void findsTheMostRelevantDocument() {
        assertEquals(LIMIT, search.search("why was my order rejected?", 1).get(0).getDocument());
        assertEquals(BOOK, search.search("how does the order book use price", 1).get(0).getDocument());
    }

    @Test
    public void returnsBestFirstAndAtMostK() {
        List<VectorSearch.Match> all = search.search("the order limit", 3);
        assertEquals(3, all.size());
        assertEquals(LIMIT, all.get(0).getDocument());
        assertTrue(all.get(0).getScore() > all.get(1).getScore());
        assertTrue(all.get(1).getScore() > all.get(2).getScore());

        List<VectorSearch.Match> two = search.search("the order limit", 2);
        assertEquals(2, two.size());
        assertEquals(LIMIT, two.get(0).getDocument());
        assertEquals(all.get(1).getDocument(), two.get(1).getDocument());
    }

    @Test
    public void unknownWordsMatchNothing() {
        assertTrue(search.search("banana smoothie", 3).isEmpty());
    }

    @Test
    public void cosineComparesDirectionNotLength() {
        assertEquals(1, VectorSearch.cosine(new double[]{1, 2}, new double[]{10, 20}), 1e-9);
        assertEquals(0, VectorSearch.cosine(new double[]{1, 0}, new double[]{0, 1}), 1e-9);
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsNonPositiveK() {
        search.search("order", 0);
    }
}
