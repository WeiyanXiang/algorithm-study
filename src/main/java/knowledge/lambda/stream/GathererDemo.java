package knowledge.lambda.stream;

import java.util.List;
import java.util.stream.Gatherers;

/**
 * Java 25: stream gatherers (final since 24). A gatherer is a custom step in the middle of a stream, as a collector is
 * a custom step at the end.
 */
public class GathererDemo {

    /**
     * windowSliding(3) turns 1, 2, 3, 4 into [1, 2, 3], [2, 3, 4]
     */
    public static List<Double> movingAverage(List<Integer> numbers, int size) {
        if (numbers.size() < size) return List.of(); // or the gatherer would give one window that is too short
        return numbers.stream()
                .gather(Gatherers.windowSliding(size))
                .map(window -> window.stream().mapToInt(Integer::intValue).average().orElseThrow())
                .toList(); // since 16, and the list cannot be changed
    }

    public static void main(String[] args) {
        System.out.println(movingAverage(List.of(1, 2, 3, 4), 3)); // [2.0, 3.0]
        // windowFixed cuts a stream into batches, i.e. for database inserts
        System.out.println(List.of(1, 2, 3, 4, 5).stream().gather(Gatherers.windowFixed(2)).toList());
    }
}
