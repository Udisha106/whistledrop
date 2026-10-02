package whistledrop.service;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class CaseCodeServiceTest {

    private final CaseCodeService service = new CaseCodeService();

    @Test
    void generatedCodeHasExpectedFormat() {
        String code = service.generate();
        assertTrue(code.matches("^WD-[A-Z2-7]{4}-[A-Z2-7]{4}-[A-Z2-7]{4}-[A-Z2-7]{4}$"), code);
    }

    @Test
    void generatedCodesAreUnique() {
        Set<String> codes = new HashSet<>();
        for (int i = 0; i < 1000; i++) {
            codes.add(service.generate());
        }
        assertEquals(1000, codes.size());
    }

    @Test
    void normalizeIgnoresCaseDashesAndSpaces() {
        assertEquals("WD7K3MQ9XP4TFH2NBR", service.normalize("wd-7k3m q9xp-4tfh-2nbr"));
    }

    @Test
    void generatedCodeSurvivesNormalizationAndIsWellFormed() {
        String code = service.generate();
        assertTrue(service.isWellFormed(service.normalize(code)));
    }

    @Test
    void malformedCodesAreRejected() {
        assertFalse(service.isWellFormed(service.normalize("hello")));
        assertFalse(service.isWellFormed(service.normalize("")));
        assertFalse(service.isWellFormed(service.normalize(null)));
    }

    @Test
    void hashIsDeterministic64CharHexAndDiffersFromInput() {
        String normalized = service.normalize(service.generate());
        String h1 = service.hash(normalized);
        assertEquals(h1, service.hash(normalized));
        assertEquals(64, h1.length());
        assertNotEquals(normalized, h1);
    }
}