package ai;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

/**
 * TF-IDF: a word counts more when it is frequent in this text (TF) and rare across all the texts (IDF).
 * <p>
 * Each distinct word in the corpus is one dimension of the vector. Words that are not in the corpus are ignored.
 */
public class TfIdfEmbedder implements TextEmbedder {
    private final Map<String, Integer> wordToDimension = new HashMap<>();
    private final double[] idf;

    public TfIdfEmbedder(List<String> corpus) {
        Map<String, Integer> docsContaining = new HashMap<>();
        for (String doc : corpus) {
            for (String word : new HashSet<>(tokenize(doc))) {
                docsContaining.merge(word, 1, Integer::sum);
                wordToDimension.putIfAbsent(word, wordToDimension.size());
            }
        }
        idf = new double[wordToDimension.size()];
        for (Map.Entry<String, Integer> e : wordToDimension.entrySet()) {
            // smoothed, so a word that is in every document still has a small positive weight
            idf[e.getValue()] = 1 + Math.log((1.0 + corpus.size()) / (1.0 + docsContaining.get(e.getKey())));
        }
    }

    @Override
    public double[] embed(String text) {
        double[] vector = new double[idf.length];
        for (String word : tokenize(text)) {
            Integer dimension = wordToDimension.get(word);
            // adding the idf once per occurrence gives tf * idf
            if (dimension != null) vector[dimension] += idf[dimension];
        }
        return vector;
    }

    private static List<String> tokenize(String text) {
        List<String> words = new ArrayList<>();
        for (String word : text.toLowerCase().split("[^a-z0-9]+")) {
            if (!word.isEmpty()) words.add(word);
        }
        return words;
    }
}
