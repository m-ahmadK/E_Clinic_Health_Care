import java.util.UUID;

public class PasswordsTest {
    public static void main(String[] args) {
        String sample = UUID.randomUUID().toString();
        String record = Passwords.hash(sample);
        assert record.length() <= 100;
        assert !record.equals(Passwords.hash(sample));
        assert Passwords.verify(sample, record);
        assert !Passwords.verify(sample + "x", record);
        assert !Passwords.verify(sample, sample);
        assert !Passwords.verify(sample, null);
        assert !Passwords.verify(sample, record.substring(0, 30) + "!:");
        assert Passwords.verify(sample, Passwords.migrate(sample));
        assert record.equals(Passwords.migrate(record));
        assert Passwords.migrate(null) == null;
        assert !Passwords.verify("", "");
        System.out.println("11 password assertions passed");
    }
}
