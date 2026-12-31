package ai;

import static org.junit.Assert.assertEquals;

import java.util.List;
import java.util.Set;
import org.junit.Before;
import org.junit.Test;

public class SecureSearchTest {
    private static final String SALARY = "salary review for managers";
    private static final String PAYDAY = "salary is paid on the last working day of each month";
    private static final String DRAFT = "salary draft";

    private SecureSearch search;

    @Before
    public void setUp() {
        search = new SecureSearch(new TfIdfEmbedder(List.of(SALARY, PAYDAY, DRAFT)));
        search.add(new SecureSearch.Document(SALARY, Set.of("hr")));
        search.add(new SecureSearch.Document(PAYDAY, Set.of("hr", "staff")));
        search.add(new SecureSearch.Document(DRAFT, Set.of()));
    }

    @Test
    public void hiddenDocumentDoesNotUseUpAPlaceInTheTopK() {
        assertEquals(List.of(SALARY), search.search("salary review", Set.of("hr"), 1));
        // the best match is hidden from staff, so they get the next one and not an empty list
        assertEquals(List.of(PAYDAY), search.search("salary review", Set.of("staff"), 1));
    }

    @Test
    public void noSharedGroupMeansNoResult() {
        assertEquals(List.of(), search.search("salary", Set.of("guest"), 3));
        assertEquals(List.of(), search.search("salary", Set.of(), 3));
    }
}
