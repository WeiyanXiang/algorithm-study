package knowledge;

/**
 * Sealed types (Java 17) with pattern matching for switch and record patterns (Java 21).
 * <p>
 * The switch has no default on purpose. When someone adds a new Shape, it stops compiling until they handle it.
 */
public class SealedSwitchDemo {

    public sealed interface Shape permits Circle, Rectangle {
    }

    public record Circle(double radius) implements Shape {
    }

    public record Rectangle(double width, double height) implements Shape {
    }

    public static String describe(Shape shape) {
        return switch (shape) {
            case Circle(var radius) -> "circle with radius " + radius;
            // cases are tried from top to bottom, so the one with a condition comes first
            case Rectangle(var width, var height) when width == height -> "square with side " + width;
            case Rectangle(var width, var height) -> "rectangle " + width + " x " + height;
        };
    }

    public static void main(String[] args) {
        System.out.println(describe(new Circle(1)));
        System.out.println(describe(new Rectangle(2, 2)));
        System.out.println(describe(new Rectangle(2, 3)));
    }
}
