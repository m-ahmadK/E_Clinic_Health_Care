import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

final class Passwords {
    private static final String PREFIX = "pbkdf2-sha256:600000:";
    private static final SecureRandom RANDOM = new SecureRandom();

    private Passwords() {}

    private static byte[] derive(String password, byte[] salt) {
        PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, 600000, 256);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Password hashing unavailable", e);
        } finally {
            spec.clearPassword();
        }
    }

    static String hash(String password) {
        if (password == null || password.isEmpty()) {
            throw new IllegalArgumentException("A password is required");
        }
        byte[] salt = new byte[16];
        RANDOM.nextBytes(salt);
        Base64.Encoder encoder = Base64.getEncoder();
        return PREFIX + encoder.encodeToString(salt) + ":"
                + encoder.encodeToString(derive(password, salt));
    }

    static boolean verify(String password, String record) {
        if (password == null || password.isEmpty() || record == null
                || !record.startsWith(PREFIX)) return false;
        String[] fields = record.substring(PREFIX.length()).split(":", -1);
        if (fields.length != 2) return false;
        try {
            byte[] salt = Base64.getDecoder().decode(fields[0]);
            byte[] expected = Base64.getDecoder().decode(fields[1]);
            return salt.length == 16 && expected.length == 32
                    && MessageDigest.isEqual(expected, derive(password, salt));
        } catch (IllegalArgumentException invalidEncoding) {
            return false;
        }
    }

    static String migrate(String previous) {
        if (previous == null || previous.isEmpty() || previous.startsWith("pbkdf2-")) {
            return previous;
        }
        return hash(previous);
    }
}
