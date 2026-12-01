package cis3723.okbu.edu;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class SafeTextTest {
    @Test
    void escapesControlCharactersAndKeepsOrdinaryText() {
        assertEquals("b1-b2 is fine", SafeText.printable("b1-b2 is fine"));
        assertEquals("\\u001b]52;c;x\\u0007", SafeText.printable("\u001b]52;c;x\u0007"));
        assertEquals("a\\u000ab\\u009bc\\u202ed", SafeText.printable("a\nb\u009bc‮d"));
        assertEquals("null", SafeText.printable(null));
    }

    @Test
    void shortensVeryLongText() {
        String shown = SafeText.printable("x".repeat(1_000));

        assertEquals(SafeText.MAX_LENGTH + 3, shown.length());
        assertTrue(shown.endsWith("..."));
    }
}
