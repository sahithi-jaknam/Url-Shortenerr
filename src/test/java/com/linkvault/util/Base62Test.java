package com.linkvault.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class Base62Test {

    @Test
    void encodesKnownValues() {
        assertEquals("A", Base62.encode(0));
        assertEquals("B", Base62.encode(1));
        assertEquals("C", Base62.encode(2));
        assertEquals("Z", Base62.encode(25));
        assertEquals("a", Base62.encode(26));
        assertEquals("9", Base62.encode(61));
        assertEquals("BA", Base62.encode(62));
        assertEquals("CB", Base62.encode(125));
    }

    @Test
    void decodeUndoesEncode() {
        long[] ids = {0, 1, 61, 62, 63, 125, 3844, 999_999, 1_000_000_000L, Long.MAX_VALUE};
        for (long id : ids) {
            assertEquals(id, Base62.decode(Base62.encode(id)));
        }
    }

    @Test
    void everyIdGetsADifferentCode() {
        java.util.Set<String> seen = new java.util.HashSet<>();
        for (long id = 1; id <= 100_000; id++) {
            seen.add(Base62.encode(id));
        }
        assertEquals(100_000, seen.size());
    }

    @Test
    void rejectsBadInput() {
        assertThrows(IllegalArgumentException.class, () -> Base62.encode(-1));
        assertThrows(IllegalArgumentException.class, () -> Base62.decode(""));
        assertThrows(IllegalArgumentException.class, () -> Base62.decode(null));
        assertThrows(IllegalArgumentException.class, () -> Base62.decode("ab-"));
    }

    @Test
    void tooLongCodeOverflows() {
        assertThrows(ArithmeticException.class, () -> Base62.decode("99999999999999"));
    }
}
