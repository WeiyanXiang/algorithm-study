package ai;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;

/**
 * Finds the k documents most similar to a query. This is the retrieval step of RAG (retrieval-augmented generation):
 * the documents found here are what you would put in the prompt of a language model.
 * <p>
 * Every document is compared with the query, and a min-heap of size k keeps the best ones. For n documents and vectors
 * of length d, a search takes O(n * d + n * log k) time and O(k) extra space, instead of sorting all n scores.
 */
public class VectorSearch {
    private final TextEmbedder embedder;
    private final List<String> documents = new ArrayList<>();
    private final List<double[]> vectors = new ArrayList<>();

    public VectorSearch(TextEmbedder embedder) {
        this.embedder = embedder;
    }

    public void add(String document) {
        documents.add(document);
        vectors.add(embedder.embed(document));
    }

    /**
     * @return at most k matches, best first. Documents with no similarity to the query are left out.
     */
    public List<Match> search(String query, int k) {
        if (k <= 0) throw new IllegalArgumentException("k must be positive");
        double[] queryVector = embedder.embed(query);
        Comparator<Match> byScore = Comparator.comparingDouble(Match::getScore);
        PriorityQueue<Match> best = new PriorityQueue<>(byScore);
        for (int i = 0; i < documents.size(); i++) {
            double score = cosine(queryVector, vectors.get(i));
            if (score <= 0) continue;
            best.offer(new Match(documents.get(i), score));
            // the weakest match is on top of the heap
            if (best.size() > k) best.poll();
        }
        List<Match> res = new ArrayList<>(best);
        Collections.sort(res, byScore.reversed());
        return res;
    }

    /**
     * Cosine of the angle between two vectors: 1 is the same direction, 0 is nothing in common. It ignores vector
     * length, so a long document does not win just because it has more words.
     */
    static double cosine(double[] a, double[] b) {
        double dot = 0, aa = 0, bb = 0;
        for (int i = 0; i < a.length; i++) {
            dot += a[i] * b[i];
            aa += a[i] * a[i];
            bb += b[i] * b[i];
        }
        if (aa == 0 || bb == 0) return 0;
        return dot / (Math.sqrt(aa) * Math.sqrt(bb));
    }

    public static class Match {
        private final String document;
        private final double score;

        Match(String document, double score) {
            this.document = document;
            this.score = score;
        }

        public String getDocument() {
            return document;
        }

        public double getScore() {
            return score;
        }
    }
}
