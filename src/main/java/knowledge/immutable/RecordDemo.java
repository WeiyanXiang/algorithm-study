package knowledge.immutable;

import java.util.List;

/**
 * Java 17: records (final since 16). The short version of {@link ImmutableClassDemo}: Java writes the constructor,
 * accessors, equals, hashCode and toString, and every field is final.
 */
public class RecordDemo {

    public record Team(String name, List<String> members) {
        // compact constructor: a place to validate and copy
        public Team {
            if (name.isBlank()) throw new IllegalArgumentException("name is required");
            // a record is only shallowly immutable, so without this copy the caller could still change the list
            members = List.copyOf(members);
        }
    }

    public static void main(String[] args) {
        Team team = new Team("blue", List.of("Ann", "Bob"));
        System.out.println(team); // Team[name=blue, members=[Ann, Bob]]
        System.out.println(team.equals(new Team("blue", List.of("Ann", "Bob")))); // true, compares the values
    }
}
