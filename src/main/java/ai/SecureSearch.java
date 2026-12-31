package ai;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Set;

/**
 * Vector search that only looks at documents the user may read.
 * <p>
 * The permission check comes before the top k is chosen. Checking afterwards has two problems: hidden documents use up
 * places in the top k, so the user gets too few results, and one forgotten check puts secret text in the prompt. Telling
 * the model to keep a secret is not a control, so the text must never reach it.
 */
public class SecureSearch {
    /**
     * @param readers groups that may read the document. An empty set means nobody.
     */
    public record Document(String text, Set<String> readers) {
    }

    private record Entry(Document document, double[] vector) {
    }

    private final TextEmbedder embedder;
    private final List<Entry> entries = new ArrayList<>();

    public SecureSearch(TextEmbedder embedder) {
        this.embedder = embedder;
    }

    public void add(Document document) {
        entries.add(new Entry(document, embedder.embed(document.text())));
    }

    /**
     * @param userGroups groups of the signed-in person, taken from the login and never from the question
     */
    public List<String> search(String query, Set<String> userGroups, int k) {
        double[] queryVector = embedder.embed(query);
        Comparator<Entry> byScore = Comparator.comparingDouble(e -> VectorSearch.cosine(queryVector, e.vector()));
        return entries.stream()
                .filter(e -> !Collections.disjoint(e.document().readers(), userGroups)) // at least one group in common
                .sorted(byScore.reversed())
                .limit(k)
                .map(e -> e.document().text())
                .toList();
    }
}
