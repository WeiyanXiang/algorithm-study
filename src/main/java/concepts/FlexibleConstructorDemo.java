package concepts;

/**
 * Java 25: a constructor can run code before super(...). See {@link InitialisationSteps} for the usual order.
 * <p>
 * It can check arguments and set its own fields, but it cannot read "this" yet.
 */
public class FlexibleConstructorDemo {

    static class Base {
        final String label;

        Base() {
            label = describe(); // calls the subclass method before the subclass constructor has finished
        }

        String describe() {
            return "base";
        }
    }

    static class OldStyle extends Base {
        private final String name;

        OldStyle(String name) {
            super(); // describe() runs in here, while name is still null
            this.name = name;
        }

        @Override
        String describe() {
            return "name is " + name;
        }
    }

    static class NewStyle extends Base {
        private final String name;

        NewStyle(String name) {
            if (name.isBlank()) throw new IllegalArgumentException("name is required"); // fails before Base runs
            this.name = name;
            super();
        }

        @Override
        String describe() {
            return "name is " + name;
        }
    }

    public static void main(String[] args) {
        System.out.println(new OldStyle("ann").label); // name is null
        System.out.println(new NewStyle("ann").label); // name is ann
    }
}
