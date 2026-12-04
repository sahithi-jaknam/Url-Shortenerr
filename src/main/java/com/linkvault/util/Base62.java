package com.linkvault.util;

/**
 * Converts a number (the database id) to a short text code and back.
 *
 * Base62 = counting with 62 symbols instead of 10:
 *   A-Z  -> 0..25
 *   a-z  -> 26..51
 *   0-9  -> 52..61
 *
 * Examples:  1 -> "B",  61 -> "9",  62 -> "BA",  125 -> "CB"
 */
public final class Base62 {

    private static final String ALPHABET =
            "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
    private static final int BASE = ALPHABET.length(); // 62

    private Base62() {
    }

    /** number -> code */
    public static String encode(long id) {
        if (id < 0) {
            throw new IllegalArgumentException("id must not be negative: " + id);
        }
        if (id == 0) {
            return String.valueOf(ALPHABET.charAt(0));
        }
        StringBuilder sb = new StringBuilder();
        while (id > 0) {
            sb.append(ALPHABET.charAt((int) (id % BASE))); // remainder = next symbol (right to left)
            id /= BASE;
        }
        return sb.reverse().toString();
    }

    /** code -> number */
    public static long decode(String code) {
        if (code == null || code.isEmpty()) {
            throw new IllegalArgumentException("code must not be empty");
        }
        long result = 0;
        for (int i = 0; i < code.length(); i++) {
            int digit = ALPHABET.indexOf(code.charAt(i));
            if (digit < 0) {
                throw new IllegalArgumentException("Invalid Base62 character: " + code.charAt(i));
            }
            // throws ArithmeticException if the number gets too big for a long
            result = Math.addExact(Math.multiplyExact(result, (long) BASE), digit);
        }
        return result;
    }
}
