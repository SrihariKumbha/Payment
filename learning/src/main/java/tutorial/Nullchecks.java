package tutorial;

import java.util.Objects;

public class Nullchecks {
    public static void main(String[] args) {
        String k = "";

        checkforNull(k);
    }
    private static void checkforNull(String k) {
        String value = Objects.requireNonNull(k);
        System.out.println(".../////////////");
    }
}
