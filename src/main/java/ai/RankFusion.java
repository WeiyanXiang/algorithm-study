package ai;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Hybrid search: merges a keyword ranking and a vector ranking with reciprocal rank fusion (RRF).
 * <p>
 * Keyword search is good at exact terms such as error codes, and vector search at similar meaning. Their scores are on
 * different scales and cannot be added, so RRF uses only the position in each list: a document gets 1 / (K + rank) from
 * every list it appears in.
 */
public class RankFusion {
    // the usual default. A larger K makes the gap between rank 1 and rank 2 matter less
    private static final int K = 60;

    /**
     * @param rankings one list of document ids per search, best first, with no id twice in the same list
     * @return all ids, best first
     */
    public static List<String> fuse(List<List<String>> rankings) {
        Map<String, Double> scores = new HashMap<>();
        for (List<String> ranking : rankings) {
            for (int i = 0; i < ranking.size(); i++) {
                scores.merge(ranking.get(i), 1.0 / (K + i + 1), Double::sum);
            }
        }
        // the second sort keeps the id order for equal scores, so the result is always the same
        return scores.keySet().stream()
                .sorted()
                .sorted(Comparator.comparing(scores::get, Comparator.reverseOrder()))
                .toList();
    }
}
