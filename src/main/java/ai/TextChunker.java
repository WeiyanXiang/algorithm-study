package ai;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Splits a long text into chunks of words before indexing it for RAG, so a search returns a passage and not a whole
 * document.
 * <p>
 * Neighbouring chunks share some words. Any passage of up to overlap + 1 words is therefore whole in at least one chunk,
 * even when it crosses a boundary. The cost is that the shared words are stored twice.
 */
public class TextChunker {
    private final int size;
    private final int overlap;

    public TextChunker(int size, int overlap) {
        // the window moves by size - overlap, so it would never advance if overlap reached size
        if (overlap < 0 || overlap >= size) throw new IllegalArgumentException("need 0 <= overlap < size");
        this.size = size;
        this.overlap = overlap;
    }

    public List<String> chunk(String text) {
        List<String> res = new ArrayList<>();
        if (text.trim().isEmpty()) return res;
        String[] words = text.trim().split("\\s+");
        int start = 0, end;
        do {
            end = Math.min(start + size, words.length);
            res.add(String.join(" ", Arrays.copyOfRange(words, start, end)));
            start += size - overlap;
        } while (end < words.length);
        return res;
    }
}
