# Лаб 16 — Тест дизайны хүснэгт (Хэсэг 1)

Спецификаци — `TicketPricing.java`-гийн Javadoc. Доорх бүх хүлээгдэх үр дүнг **зөвхөн спецификациас** тооцсон
(кодыг "үнэн" гэж аваагүй). Энэ файл тестүүдээс ӨМНӨ тусдаа commit-оор орсон.

## 1. Equivalence partitioning — ангиуд

### basePrice(age)

| № | Анги | Муж | Хүлээгдэх үр дүн |
|---|------|-----|------------------|
| E1 | Хүчингүй доод | age < 0 | IllegalArgumentException |
| E2 | Багачууд | 0 <= age <= 5 | 0 |
| E3 | Хүүхэд | 6 <= age <= 17 | 5000 |
| E4 | Том хүн | 18 <= age <= 64 | 10000 |
| E5 | Ахмад | 65 <= age <= 120 | 4000 |
| E6 | Хүчингүй дээд | age > 120 | IllegalArgumentException |

### finalPrice(age, weekend, groupSize) — нэмэлт хэмжигдэхүүнүүд

| № | Анги | Муж/утга | Хүлээгдэх нөлөө |
|---|------|----------|-----------------|
| F1 | Энгийн өдөр | weekend = false | нэмэгдэлгүй: үнэ = basePrice(age) |
| F2 | Амралтын өдөр | weekend = true | +20%: үнэ = basePrice(age) * 120 / 100 |
| F3 | Хүчингүй бүлэг | groupSize < 1 | IllegalArgumentException |
| F4 | Жижиг бүлэг / ганцаараа | 1 <= groupSize <= 9 | хөнгөлөлтгүй |
| F5 | Том бүлэг | groupSize >= 10 | нэмэгдлийн ДАРААХ үнээс −15%: үнэ * 85 / 100 |
| F6 | Хүчингүй нас (finalPrice-ээр) | age < 0 эсвэл age > 120, groupSize хүчинтэй | IllegalArgumentException (basePrice-аас) |

Хүлээгдэх утгууд (спецификациас гараар тооцов, бүгд бүхэл тоонд яг гарна):

| Суурь | Энгийн, 1 хүн | Амралт, 1 хүн (+20%) | Энгийн, 10+ (−15%) | Амралт, 10+ (+20% → −15%) |
|-------|---------------|----------------------|--------------------|---------------------------|
| 0 (багачууд) | 0 | 0 | 0 | 0 |
| 5000 (хүүхэд) | 5000 | 6000 | 4250 | 5100 |
| 10000 (том хүн) | 10000 | 12000 | 8500 | 10200 |
| 4000 (ахмад) | 4000 | 4800 | 3400 | 4080 |

## 2. Boundary value analysis — зааг утгууд

| Зааг | Тестлэх утгууд | Яагаад |
|------|----------------|--------|
| -1 / 0 | -1, 0 | E1/E2: хүчингүй ↔ багачуудын доод зааг |
| 5 / 6 | 5, 6 | E2/E3: үнэгүй ↔ хүүхдийн үнэ (`<= 5` vs `< 6` андуурах эрсдэл) |
| 17 / 18 | 17, 18 | E3/E4: хүүхэд ↔ том хүн |
| 64 / 65 | 64, 65 | E4/E5: том хүн ↔ ахмад (`>= 65` vs `> 65`) |
| 120 / 121 | 120, 121 | E5/E6: ахмадын дээд зааг ↔ хүчингүй |
| Integer.MIN_VALUE, Integer.MAX_VALUE | MIN, MAX | Хүчингүй ангиудын хэт утга (робаст байдал) |
| groupSize 0 / 1 | 0, 1 | F3/F4: хүчингүй ↔ хамгийн бага хүчинтэй бүлэг |
| groupSize 9 / 10 | 9, 10 | F4/F5: хөнгөлөлтгүй ↔ 15% хөнгөлөлт (`>= 10` vs `> 10`) |
| groupSize -1 | -1 | F3 дотор сөрөг утга |
| weekend false / true | false, true | F1/F2: boolean-ийн хоёр утга; нэмэгдлийн ХЭМЖЭЭ (20%) яг шалгагдана |
| weekend × groupSize 10 | (true, 10) | Дараалал: нэмэгдэл ЭХЛЭЭД, хөнгөлөлт ДАРАА нь (10000 → 12000 → 10200) |

## 3. Тестийн төлөвлөгөө

Мөр бүр нэг JUnit тест (эсвэл `@ParameterizedTest`-ийн нэг мөр). Тестийн нэрс `TicketPricingSpecTest`-ийнхтэй таарна.

| ID | Дуудлага | Хүлээгдэх үр дүн | EP/BVA эх | JUnit тест |
|----|----------|------------------|-----------|------------|
| T1 | basePrice(-1) | IllegalArgumentException | E1, зааг -1/0 | `basePriceRejectsInvalidAge` |
| T2 | basePrice(121) | IllegalArgumentException | E6, зааг 120/121 | `basePriceRejectsInvalidAge` |
| T3 | basePrice(Integer.MIN_VALUE) | IllegalArgumentException | E1 хэт утга | `basePriceRejectsInvalidAge` |
| T4 | basePrice(Integer.MAX_VALUE) | IllegalArgumentException | E6 хэт утга | `basePriceRejectsInvalidAge` |
| T5 | basePrice(0) | 0 | E2 доод зааг | `basePriceAtBoundaries` |
| T6 | basePrice(5) | 0 | E2 дээд зааг | `basePriceAtBoundaries` |
| T7 | basePrice(6) | 5000 | E3 доод зааг | `basePriceAtBoundaries` |
| T8 | basePrice(17) | 5000 | E3 дээд зааг | `basePriceAtBoundaries` |
| T9 | basePrice(18) | 10000 | E4 доод зааг | `basePriceAtBoundaries` |
| T10 | basePrice(64) | 10000 | E4 дээд зааг | `basePriceAtBoundaries` |
| T11 | basePrice(65) | 4000 | E5 доод зааг | `basePriceAtBoundaries` |
| T12 | basePrice(120) | 4000 | E5 дээд зааг | `basePriceAtBoundaries` |
| T13 | finalPrice(30, false, 0) | IllegalArgumentException | F3, зааг 0/1 | `finalPriceRejectsInvalidGroupSize` |
| T14 | finalPrice(30, false, -1) | IllegalArgumentException | F3 сөрөг | `finalPriceRejectsInvalidGroupSize` |
| T15 | finalPrice(-1, false, 1) | IllegalArgumentException | F6 | `finalPriceRejectsInvalidAge` |
| T16 | finalPrice(121, true, 10) | IllegalArgumentException | F6 | `finalPriceRejectsInvalidAge` |
| T17 | finalPrice(30, false, 1) | 10000 | F1 + F4, зааг 0/1 | `finalPriceCombinations` |
| T18 | finalPrice(30, true, 1) | 12000 | F2: нэмэгдэл яг 20% | `finalPriceCombinations` |
| T19 | finalPrice(30, false, 9) | 10000 | F4 дээд зааг | `finalPriceCombinations` |
| T20 | finalPrice(30, false, 10) | 8500 | F5 доод зааг | `finalPriceCombinations` |
| T21 | finalPrice(30, true, 9) | 12000 | F2 + F4 дээд зааг | `finalPriceCombinations` |
| T22 | finalPrice(30, true, 10) | 10200 | F2 + F5: дараалал (нэмэгдэл → хөнгөлөлт) | `finalPriceCombinations` |
| T23 | finalPrice(12, true, 1) | 6000 | E3 + F2 | `finalPriceCombinations` |
| T24 | finalPrice(12, true, 10) | 5100 | E3 + F2 + F5 | `finalPriceCombinations` |
| T25 | finalPrice(70, true, 1) | 4800 | E5 + F2 | `finalPriceCombinations` |
| T26 | finalPrice(70, false, 10) | 3400 | E5 + F5 | `finalPriceCombinations` |
| T27 | finalPrice(3, true, 10) | 0 | E2 + F2 + F5 (0-ийн хувь 0) | `finalPriceCombinations` |
| T28 | finalPrice(65, true, 1) | 4800 | E5 зааг finalPrice-ээр | `finalPriceCombinations` |
| T29 | finalPrice(5, true, 1) | 0 | E2 зааг finalPrice-ээр | `finalPriceCombinations` |

АНХААР: хүлээгдэх үр дүнг СПЕЦИФИКАЦИАС тооцсон — кодоос БИШ!
Код спецификациас зөрвөл тест улаан гарна — энэ бол алдаа олдлоо гэсэн үг (Лаб 14-ийн сургамж).
