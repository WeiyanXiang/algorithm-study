package concepts.concurrent;

/**
 * Java 25: scoped values, a safer choice than {@link ThreadLocalDemo} for passing data such as the current user down to
 * the methods you call.
 * <p>
 * The value cannot be changed, and it is gone when run() ends. There is no remove() to forget, which is the usual cause
 * of ThreadLocal leaks in thread pools.
 */
public class ScopedValueDemo {
    private static final ScopedValue<String> USER = ScopedValue.newInstance();

    public static String currentUser() {
        return USER.orElse("nobody");
    }

    public static void runAs(String user, Runnable action) {
        ScopedValue.where(USER, user).run(action);
    }

    public static void main(String[] args) {
        runAs("ann", () -> {
            System.out.println(currentUser()); // ann
            runAs("bob", () -> System.out.println(currentUser())); // bob, only inside this block
            System.out.println(currentUser()); // ann again
        });
        System.out.println(currentUser()); // nobody
    }
}
