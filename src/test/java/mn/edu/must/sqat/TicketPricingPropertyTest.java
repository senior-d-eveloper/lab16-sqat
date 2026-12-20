package mn.edu.must.sqat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Random;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * finalPrice-ийн шинж чанарууд (property-based, Лаб 13-ын маягаар).
 *
 * <p>Хүчинтэй муж жижиг (нас 0-120, weekend 2 утга) тул бүх насыг бүрэн давтаж шалгана;
 * хүчингүй мужид тогтмол seed-тэй санамсаргүй хайлт хийнэ (давтагдах үр дүн).</p>
 */
class TicketPricingPropertyTest {

    private static final int MAX_AGE = 120;
    private static final int MAX_GROUP = 30;
    private static final long SEED = 16L;

    private final TicketPricing tp = new TicketPricing();

    @Test
    @DisplayName("P1: үр дүн хэзээ ч сөрөг биш, хамгийн ихдээ суурь үнэ + 20%")
    void priceIsNeverNegativeAndNeverAboveSurcharge() {
        for (int age = 0; age <= MAX_AGE; age++) {
            int base = tp.basePrice(age);
            for (int group = 1; group <= MAX_GROUP; group++) {
                for (boolean weekend : new boolean[] {false, true}) {
                    int price = tp.finalPrice(age, weekend, group);
                    assertTrue(price >= 0, "сөрөг үнэ: age=" + age);
                    assertTrue(price <= base * 120 / 100, "хэт өндөр үнэ: age=" + age);
                }
            }
        }
    }

    @Test
    @DisplayName("P2: бүлгийн хөнгөлөлттэй үнэ хөнгөлөлтгүйгээс их биш")
    void groupPriceNeverExceedsSinglePrice() {
        for (int age = 0; age <= MAX_AGE; age++) {
            for (boolean weekend : new boolean[] {false, true}) {
                int single = tp.finalPrice(age, weekend, 1);
                for (int group = 2; group <= MAX_GROUP; group++) {
                    assertTrue(tp.finalPrice(age, weekend, group) <= single, "age=" + age + ", group=" + group);
                }
            }
        }
    }

    @Test
    @DisplayName("P3: амралтын өдрийн үнэ энгийн өдрийнхөөс бага биш")
    void weekendPriceNeverBelowWeekday() {
        for (int age = 0; age <= MAX_AGE; age++) {
            for (int group = 1; group <= MAX_GROUP; group++) {
                assertTrue(tp.finalPrice(age, true, group) >= tp.finalPrice(age, false, group),
                        "age=" + age + ", group=" + group);
            }
        }
    }

    @Test
    @DisplayName("P4: 10+ бүлгийн үнэ бүлгийн хэмжээнээс үл хамаарна (нэг л шат)")
    void discountDoesNotDependOnGroupSizeAboveTen() {
        for (int age = 0; age <= MAX_AGE; age++) {
            for (boolean weekend : new boolean[] {false, true}) {
                int atTen = tp.finalPrice(age, weekend, 10);
                assertEquals(atTen, tp.finalPrice(age, weekend, MAX_GROUP), "age=" + age);
                assertEquals(atTen, tp.finalPrice(age, weekend, Integer.MAX_VALUE), "age=" + age);
            }
        }
    }

    @Test
    @DisplayName("P5: санамсаргүй хүчингүй нас (0-120-аас гадуур) үргэлж exception")
    void randomInvalidAgesAlwaysThrow() {
        Random random = new Random(SEED);
        for (int i = 0; i < 1000; i++) {
            int age = random.nextBoolean() ? -1 - random.nextInt(Integer.MAX_VALUE)
                    : MAX_AGE + 1 + random.nextInt(Integer.MAX_VALUE - MAX_AGE);
            assertThrows(IllegalArgumentException.class, () -> tp.basePrice(age), "age=" + age);
            assertThrows(IllegalArgumentException.class, () -> tp.finalPrice(age, false, 1), "age=" + age);
        }
    }

    @Test
    @DisplayName("P6: санамсаргүй хүчингүй бүлэг (< 1) үргэлж exception")
    void randomInvalidGroupSizesAlwaysThrow() {
        Random random = new Random(SEED);
        for (int i = 0; i < 1000; i++) {
            int group = -random.nextInt(Integer.MAX_VALUE);
            int age = random.nextInt(MAX_AGE + 1);
            assertThrows(IllegalArgumentException.class, () -> tp.finalPrice(age, random.nextBoolean(), group),
                    "group=" + group);
        }
    }
}
