package cr.fezu.obraflow.gdu;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;
import static org.junit.jupiter.api.Assertions.*;

class PasswordEncoderTest {
    @Test
    void argon2idConSalIndividual() {
        PasswordEncoder encoder = new SeguridadConfig().passwordEncoder();
        String prueba = "solo-prueba-unitaria-123";
        String hash1 = encoder.encode(prueba);
        String hash2 = encoder.encode(prueba);
        assertTrue(hash1.startsWith("$argon2id$"));
        assertTrue(hash1.contains("m=19456,t=2,p=1"));
        assertTrue(encoder.matches(prueba, hash1));
        assertFalse(encoder.matches("incorrecta", hash1));
        assertNotEquals(hash1, hash2);
    }
}
