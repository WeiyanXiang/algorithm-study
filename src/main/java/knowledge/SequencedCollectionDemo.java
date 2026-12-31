package knowledge;

import java.util.LinkedHashSet;
import java.util.List;

/**
 * Java 21: sequenced collections. List, Deque, LinkedHashSet and LinkedHashMap now share methods for the first element,
 * the last element and reverse order. Before, the last element of a LinkedHashSet needed a loop over all of it.
 */
public class SequencedCollectionDemo {

    /**
     * Keeps the last few items a user opened, without duplicates.
     */
    public static class RecentItems {
        private final int capacity;
        private final LinkedHashSet<String> items = new LinkedHashSet<>();

        public RecentItems(int capacity) {
            this.capacity = capacity;
        }

        public void open(String item) {
            items.addLast(item); // unlike add(), it moves an item that is already there to the end
            if (items.size() > capacity) items.removeFirst();
        }

        public List<String> newestFirst() {
            return List.copyOf(items.reversed()); // reversed() is a view, so copy it before giving it away
        }
    }

    public static void main(String[] args) {
        RecentItems recent = new RecentItems(2);
        List.of("a", "b", "a", "c").forEach(recent::open);
        System.out.println(recent.newestFirst()); // [c, a]
    }
}
