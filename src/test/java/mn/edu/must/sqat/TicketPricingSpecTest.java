package mn.edu.must.sqat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * Спецификациас (Javadoc) бичсэн EP + BVA тестүүд — test-design.md-ийн T1-T29.
 *
 * <p>Хүлээгдэх утга бүрийг кодоос биш, спецификациас тооцсон.</p>
 */
class TicketPricingSpecTest {

    private final TicketPricing tp = new TicketPricing();

    @ParameterizedTest(name = "basePrice({0}) -> IllegalArgumentException")
    @DisplayName("T1-T4: basePrice хүчингүй нас (E1, E6) exception")
    @ValueSource(ints = {-1, 121, Integer.MIN_VALUE, Integer.MAX_VALUE})
    void basePriceRejectsInvalidAge(int age) {
        assertThrows(IllegalArgumentException.class, () -> tp.basePrice(age));
    }

    @ParameterizedTest(name = "basePrice({0}) == {1}")
    @DisplayName("T5-T12: basePrice ангийн зааг бүрийн хоёр тал")
    @CsvSource({
        "0,   0",
        "5,   0",
        "6,   5000",
        "17,  5000",
        "18,  10000",
        "64,  10000",
        "65,  4000",
        "120, 4000"
    })
    void basePriceAtBoundaries(int age, int expected) {
        assertEquals(expected, tp.basePrice(age));
    }

    @ParameterizedTest(name = "finalPrice(30, false, {0}) -> IllegalArgumentException")
    @DisplayName("T13-T14: finalPrice groupSize < 1 (F3) exception")
    @ValueSource(ints = {0, -1})
    void finalPriceRejectsInvalidGroupSize(int groupSize) {
        assertThrows(IllegalArgumentException.class, () -> tp.finalPrice(30, false, groupSize));
    }

    @ParameterizedTest(name = "finalPrice({0}, {1}, {2}) -> IllegalArgumentException")
    @DisplayName("T15-T16: finalPrice хүчингүй нас (F6) exception")
    @CsvSource({
        "-1,  false, 1",
        "121, true,  10"
    })
    void finalPriceRejectsInvalidAge(int age, boolean weekend, int groupSize) {
        assertThrows(IllegalArgumentException.class, () -> tp.finalPrice(age, weekend, groupSize));
    }

    @ParameterizedTest(name = "finalPrice({0}, {1}, {2}) == {3}")
    @DisplayName("T17-T29: finalPrice — weekend +20%, groupSize >= 10 бол -15% (нэмэгдлийн дараа)")
    @CsvSource({
        "30, false, 1,  10000",
        "30, true,  1,  12000",
        "30, false, 9,  10000",
        "30, false, 10, 8500",
        "30, true,  9,  12000",
        "30, true,  10, 10200",
        "12, true,  1,  6000",
        "12, true,  10, 5100",
        "70, true,  1,  4800",
        "70, false, 10, 3400",
        "3,  true,  10, 0",
        "65, true,  1,  4800",
        "5,  true,  1,  0"
    })
    void finalPriceCombinations(int age, boolean weekend, int groupSize, int expected) {
        assertEquals(expected, tp.finalPrice(age, weekend, groupSize));
    }
}
