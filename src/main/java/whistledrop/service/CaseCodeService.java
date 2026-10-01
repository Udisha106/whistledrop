package whistledrop.service;

import org.apache.commons.codec.binary.Base32;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.HexFormat;
import java.util.regex.Pattern;

@Service
public class CaseCodeService {

    private static final SecureRandom RANDOM = new SecureRandom();
    private static final Pattern VALID = Pattern.compile("^WD[A-Z2-7]{16}$");

    /** Returns a code like WD-7K3M-Q9XP-4TFH-2NBR (80 bits of randomness). */
    public String generate() {
        byte[] bytes = new byte[10];          // 10 bytes = exactly 16 Base32 characters
        RANDOM.nextBytes(bytes);
        String b32 = new Base32().encodeToString(bytes);
        return "WD-" + b32.substring(0, 4) + "-" + b32.substring(4, 8) + "-"
                + b32.substring(8, 12) + "-" + b32.substring(12, 16);
    }

    /** Uppercases and strips dashes and spaces, so "wd-7k3m q9xp..." still works. */
    public String normalize(String input) {
        return input == null ? "" : input.toUpperCase().replaceAll("[^A-Z0-9]", "");
    }

    public boolean isWellFormed(String normalized) {
        return VALID.matcher(normalized).matches();
    }

    /** SHA-256 hex of the normalized code. This is what gets stored in the database. */
    public String hash(String normalized) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(md.digest(normalized.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}