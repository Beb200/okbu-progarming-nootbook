package cis3723.okbu.edu;

/**
 * Makes text from files or typed input safe to print. Control characters,
 * such as the ESC that starts a terminal escape sequence, are shown as
 * {@code \\uXXXX} instead of being sent to the terminal, so a crafted saved
 * game cannot change the terminal or its clipboard.
 */
public final class SafeText {
    /** The most characters of untrusted text shown in one message. */
    static final int MAX_LENGTH = 200;

    private SafeText() {
    }

    /** Returns the text with control characters escaped, shortened to {@link #MAX_LENGTH}. */
    public static String printable(String text) {
        if (text == null) {
            return "null";
        }
        StringBuilder safe = new StringBuilder();
        for (int i = 0; i < text.length() && i < MAX_LENGTH; i++) {
            char c = text.charAt(i);
            if (Character.isISOControl(c) || Character.getType(c) == Character.FORMAT
                    || c == ' ' || c == ' ') {
                safe.append(String.format("\\u%04x", (int) c));
            } else {
                safe.append(c);
            }
        }
        if (text.length() > MAX_LENGTH) {
            safe.append("...");
        }
        return safe.toString();
    }
}
