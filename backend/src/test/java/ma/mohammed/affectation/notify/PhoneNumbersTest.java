package ma.mohammed.affectation.notify;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PhoneNumbersTest {
    @Test
    void normalisesMoroccanNumbers() {
        assertEquals("212612345678", PhoneNumbers.international("06 12 34 56 78", "212"));
        assertEquals("212712345678", PhoneNumbers.international("+212 7-12-34-56-78", "212"));
        assertEquals("212612345678", PhoneNumbers.international("00212612345678", "212"));
        assertEquals("212612345678", PhoneNumbers.international("612345678", "212"));
        assertEquals("33612345678", PhoneNumbers.international("+33 6 12 34 56 78", "212"));
        assertEquals("+212612345678", PhoneNumbers.e164("0612345678", "212"));
        assertNull(PhoneNumbers.international("  ", "212"));
        assertNull(PhoneNumbers.international(null, "212"));
    }
}
