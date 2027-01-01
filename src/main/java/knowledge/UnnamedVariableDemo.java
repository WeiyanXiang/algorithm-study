package knowledge;

/**
 * Java 25: unnamed variables and patterns (final since 22). Write _ for a value you must declare but do not use, so the
 * reader knows that it is ignored on purpose.
 */
public class UnnamedVariableDemo {

    sealed interface Message permits Text, Image, Video {
    }

    record Text(String sender, String body) implements Message {
    }

    record Image(String sender, String url) implements Message {
    }

    record Video(String sender, String url, int seconds) implements Message {
    }

    static String preview(Message message) {
        return switch (message) {
            case Text(_, var body) -> body; // takes only the field it needs
            case Image _, Video _ -> "[media]"; // one branch for two types, not allowed if they had names
        };
    }

    static int parseOrZero(String text) {
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException _) {
            return 0;
        }
    }

    public static void main(String[] args) {
        System.out.println(preview(new Text("ann", "hello"))); // hello
        System.out.println(preview(new Video("bob", "/v/1", 30))); // [media]
        System.out.println(parseOrZero("abc")); // 0
    }
}
