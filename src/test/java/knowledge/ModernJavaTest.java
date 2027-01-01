package knowledge;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

import concepts.concurrent.ScopedValueDemo;
import concepts.concurrent.VirtualThreadDemo;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import knowledge.immutable.RecordDemo.Team;
import knowledge.lambda.stream.GathererDemo;
import org.junit.Test;

public class ModernJavaTest {

    @Test
    public void recordComparesValuesAndCopiesItsList() {
        List<String> members = new ArrayList<>(List.of("Ann"));
        Team team = new Team("blue", members);
        members.add("Bob");
        assertEquals(new Team("blue", List.of("Ann")), team);
        assertThrows(IllegalArgumentException.class, () -> new Team(" ", List.of()));
    }

    @Test
    public void switchPicksTheMatchingShape() {
        assertEquals("circle with radius 1.0", SealedSwitchDemo.describe(new SealedSwitchDemo.Circle(1)));
        assertEquals("square with side 2.0", SealedSwitchDemo.describe(new SealedSwitchDemo.Rectangle(2, 2)));
        assertEquals("rectangle 2.0 x 3.0", SealedSwitchDemo.describe(new SealedSwitchDemo.Rectangle(2, 3)));
    }

    @Test
    public void gathererSlidesOverTheNumbers() {
        assertEquals(List.of(2.0, 3.0), GathererDemo.movingAverage(List.of(1, 2, 3, 4), 3));
        assertEquals(List.of(), GathererDemo.movingAverage(List.of(1, 2), 3));
    }

    @Test(timeout = 20_000)
    public void closeWaitsForAllVirtualThreads() {
        assertEquals(1000, VirtualThreadDemo.runWaitingTasks(1000, Duration.ofMillis(50)));
    }

    @Test
    public void scopedValueEndsWithItsBlock() {
        List<String> seen = new ArrayList<>();
        ScopedValueDemo.runAs("ann", () -> {
            ScopedValueDemo.runAs("bob", () -> seen.add(ScopedValueDemo.currentUser()));
            seen.add(ScopedValueDemo.currentUser());
        });
        seen.add(ScopedValueDemo.currentUser());
        assertEquals(List.of("bob", "ann", "nobody"), seen);
    }

    @Test
    public void recentItemsMoveToTheFrontWhenOpenedAgain() {
        SequencedCollectionDemo.RecentItems recent = new SequencedCollectionDemo.RecentItems(2);
        List.of("a", "b", "a", "c").forEach(recent::open);
        assertEquals(List.of("c", "a"), recent.newestFirst());
    }

    @Test
    public void unnamedPatternsIgnoreWhatIsNotNeeded() {
        assertEquals("hello", UnnamedVariableDemo.preview(new UnnamedVariableDemo.Text("ann", "hello")));
        assertEquals("[media]", UnnamedVariableDemo.preview(new UnnamedVariableDemo.Image("bob", "/i/1")));
        assertEquals("[media]", UnnamedVariableDemo.preview(new UnnamedVariableDemo.Video("bob", "/v/1", 30)));
        assertEquals(0, UnnamedVariableDemo.parseOrZero("abc"));
        assertEquals(7, UnnamedVariableDemo.parseOrZero("7"));
    }
}
