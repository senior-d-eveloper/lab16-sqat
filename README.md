# Лаб 16 — Эцсийн нэгтгэсэн даалгавар

F.CSA313 Программ хангамжийн чанарын баталгаа ба тест (2026 намар)

- **Овог нэр:** Батсүх Үнэнхүү
- **Оюутны код:** B200910012
- **GitHub:** [senior-d-eveloper](https://github.com/senior-d-eveloper)

### Орчны хувилбар (`results/versions.txt`)

```text
openjdk version "17.0.17" 2025-10-21
OpenJDK Runtime Environment Homebrew (build 17.0.17+0)
OpenJDK 64-Bit Server VM Homebrew (build 17.0.17+0, mixed mode, sharing)
Apache Maven 3.9.16 (2bdd9fddda4b155ebf8000e807eb73fd829a51d5)
Maven home: /opt/homebrew/Cellar/maven/3.9.16/libexec
Java version: 17.0.17, vendor: Microsoft, runtime: /Users/unee/Library/Java/JavaVirtualMachines/ms-17.0.17/Contents/Home
Default locale: en_MN, platform encoding: UTF-8
OS name: "mac os x", version: "26.6.2", arch: "x86_64", family: "mac"
```

## Төслийн тухай

Кино театрын тасалбарын үнийн логик `TicketPricing` (`basePrice(age)`, `finalPrice(age, weekend, groupSize)`).
Спецификаци нь классын Javadoc-д бичигдсэн; starter-ийн хэрэгжүүлэлтэд хэд хэдэн алдаа нуугдсан байв.
CI (`.github/workflows/ci.yml`) нь `mvn -B verify` — гурван хаалга: Checkstyle → JUnit 5 → JaCoCo (мөрийн хамралт ≥ 80%).

| Алхам | Хаана | Үр дүн |
|---|---|---|
| Эхлэл | `results/mvn-verify-start.txt`, `results/jacoco-start.csv`, `results/pit-start.txt` | 8 тест ногоон, `LINE_MISSED = 0` (18/18 мөр), PIT `Generated 31 mutations Killed 23 (74%)` — гэхдээ код алдаатай |
| Хамгаалагдсан main | `results/direct-push-rejected.txt` | Шууд push татгалзагдсан |
| Тест дизайн | [`test-design.md`](test-design.md) | EP: E1–E6, F1–F6; BVA; төлөвлөгөө T1–T29 |
| PR #1 | [#1](https://github.com/senior-d-eveloper/lab16-sqat/pull/1) | 29 спец тест → 🔴 9 унасан → 3 засвар → 🟢 |
| PR #2 | [#2](https://github.com/senior-d-eveloper/lab16-sqat/pull/2) | PIT 31/31 (100%), property тест 6 |

## Хамгаалагдсан main

`main` дээр **protect-main** ruleset (Enforcement: Active, Target: default branch):

| Дүрэм | Тохиргоо |
|---|---|
| Require a pull request before merging | идэвхтэй, Required approvals = **0** (ганцаарчилсан ажил) |
| Require status checks to pass | **build**, branch up to date байх |
| Block force pushes | идэвхтэй |
| Restrict deletions | идэвхтэй |
| Bypass list | **хоосон** |

`main` руу шууд push хийхэд (`results/direct-push-rejected.txt`):

```text
remote: error: GH013: Repository rule violations found for refs/heads/main.
remote: - Changes must be made through a pull request.
remote: - Required status check "build" is expected.
 ! [remote rejected] main -> main (push declined due to repository rule violations)
```

Дараа нь локал commit-ыг `git reset --hard origin/main`-ээр буцаасан. PR-уудыг merge commit-оор нэгтгэсэн тул
`main`-ийн түүхэд commit бүр (дизайн → тест → улаан → засвар → ногоон) хадгалагдсан.

## Хэсэг 1: Тест дизайн

[`test-design.md`](test-design.md) нь тестүүдээс **өмнө** тусдаа commit-оор орсон (`78e9c07 docs: EP/BVA test design from spec (before tests)`,
дараа нь `8a88903 test: ...`). Хүлээгдэх утга бүрийг зөвхөн спецификациас тооцсон:

- **EP:** basePrice — 6 анги (хүчингүй доод, багачууд 0–5, хүүхэд 6–17, том хүн 18–64, ахмад 65–120, хүчингүй дээд);
  finalPrice — weekend false/true, groupSize < 1 / 1–9 / ≥ 10, finalPrice-ээр хүчингүй нас.
- **BVA:** -1/0, 5/6, 17/18, 64/65, 120/121, `Integer.MIN_VALUE`/`MAX_VALUE`, groupSize 0/1, 9/10, weekend false/true.
- **Төлөвлөгөө:** T1–T29 → `TicketPricingSpecTest` (`@ParameterizedTest` + `@CsvSource`/`@ValueSource`, 5 метод, 29 тохиолдол).

## Хэсэг 3: PR #1 — тестүүд алдааг илчилсэн

`mvn -B test` (`results/mvn-test-red.txt`): `Tests run: 37, Failures: 9` — эхлэлийн 8 тест ногоон хэвээр, 29 спец тестийн 9 нь улаан.
9 унасан тест = **3 өөр алдаа** (нэг алдаа хэд хэдэн тестийг унагаасан).

### Алдааны хүснэгт

| Алдаа № | Мөр/код | Спецификаци юу гэдэг | Тест яаж барив (`results/mvn-test-red.txt`) | Төрөл | Засвар (commit) |
|---|---|---|---|---|---|
| 1 | `TicketPricing.java:36` `if (age <= 6) { return 0; }` | 0–5 нас үнэгүй, **6**–17 нас 5000 | `basePriceAtBoundaries[3]` basePrice(6): `expected: <5000> but was: <0>` | Зааг (off-by-one, `<=` дээр 1-ээр илүү) | `acf85d2 fix(bug-1)` → `age <= 5` |
| 2 | `TicketPricing.java:42` `if (age > 65) { return 4000; }` | **65**–120 нас ахмад, 4000 | `basePriceAtBoundaries[7]` basePrice(65): `expected: <4000> but was: <10000>`; мөн `finalPriceCombinations[12]` (65, true, 1): `expected: <4800> but was: <10500>` | Зааг (`>` vs `>=`) | `0d3486f fix(bug-2)` → `age >= 65` |
| 3 | `TicketPricing.java:55` `price = price + price / 20;` | weekend бол суурь үнэ дээр **20%** нэмэгдэл (`/ 20` нь 5%) | `finalPriceCombinations[2]` (30, true, 1): `expected: <12000> but was: <10500>`; мөн [5], [6], [7], [8], [9] (жишээ нь (12, true, 10): `expected: <5100> but was: <4462>`) | Тогтмол (буруу хувь) | `24194a9 fix(bug-3)` → `price * 120 / 100` |

`finalPriceCombinations[12]` нь алдаа #2 ба #3-ыг зэрэг илрүүлсэн (65 насыг том хүн гэж 10000 авч, дээр нь 5% нэмсэн → 10500).
`groupSize >= 10` болон 15% хөнгөлөлт (`price * 85 / 100`, нэмэгдлийн дараа) спецификацитай таарсан — T19/T20 (9/10 зааг) ногоон.

Засварын гурван commit зөвхөн `src/main/java/.../TicketPricing.java`-ийг өөрчилсөн (нийт 3 мөр). Тестийг өөрчлөөгүй.
Засвар тус бүрийг тусад нь push хийсэн тул PR #1-ийн Checks-д CI-ийн түүх үлдсэн: 🔴 тест → 🔴 bug-1 → 🔴 bug-2 → 🟢 bug-3 → 🟢 нотолгоо.
`mvn -B clean verify` (`results/mvn-verify-fixed.txt`): `Tests run: 37, Failures: 0`, `You have 0 Checkstyle violations.`, `All coverage checks have been met.`, `BUILD SUCCESS`.

### Self-review (PR #1, inline, `review-checklist.md`)

| Олдвор | Checklist-ийн чиглэл | Шийдвэр |
|---|---|---|
| `TicketPricingSpecTest.java:68` — T22 "нэмэгдэл → хөнгөлөлт дараалал"-ыг шалгана гэсэн ч `10000·1.2·0.85 = 10000·0.85·1.2 = 10200`; 5000, 4000 дээр ч ижил тул эсрэг дараалал ч тест давна | 2. Тестүүд | Хүлээн зөвшөөрсөн: одоогийн суурь үнүүд дээр дараалал **ажиглагдахгүй** (тестлэх боломжгүй) — хязгаарлалт гэж энд тэмдэглэв |
| `TicketPricing.java:55` — `120 / 100`, `85 / 100` нэргүй тогтмол; алдаа #3 яг ийм тогтмолын алдаа байсан. Үржүүлээд хуваах нь нарийвчлал алдахгүй, overflow байхгүй | 3. Уншигдах байдал, 5. Дизайн, 1. Зөв байдал | Хойшлуулсан: засварын diff-ийг 1 мөр/алдаа байлгахын тулд refactor хийгээгүй |
| `TicketPricing.java:42` — `>= 65` спецификацийн "65–120"-тай таарч, 64/65 зааг T10/T11/T28-аар хамгаалагдсан | 1. Зөв байдал (off-by-one) | Батлагдсан ✅ |
| Review-ийн ерөнхий сэтгэгдэл: тайлбар юу + яагаад + хэрхэн тестэлснийг агуулсан, оролт шалгагдсан | 6. Процесс, 4. Аюулгүй байдал | — |

## Хэсэг 4: PR #2 — mutation score (PIT)

| Хэмжилт | Файл | Тест | Generated | Killed | Score |
|---|---|---|---|---|---|
| Эхлэл (алдаатай код) | `results/pit-start.txt` | 8 | 31 | 23 | 74% |
| **Өмнө** (засварласан код, PR #1-ийн дараа) | `results/pit-before.txt` | 37 | **31** | **31** | **100%** |
| **Дараа** (property тест нэмсний дараа) | `results/pit-after.txt` | 43 | **31** | **31** | **100%** |
| Шинжилгээ: зөвхөн starter-ийн 8 тест, засварласан код | `results/pit-starter-tests-only.txt` | 8 | 31 | 23 | 74% |
| Шинжилгээ: `-Dmutators=ALL` | `results/pit-all-mutators.txt` | 37 | 57 | 57 | 100% |

### Яагаад PR #2-ын эхэнд амьд мутант үлдээгүй вэ

PR #1-ийн зааг тестүүд аль хэдийн бүх мутантыг алсан. Үүнийг батлахын тулд засварласан код дээр **зөвхөн starter-ийн 8 тестийг**
ажиллуулахад 8 мутант амьд үлдсэн (`results/pit-starter-tests-only.txt`). Тэдгээрийг PR #1-ийн аль тест алсан нь:

| Амьд үлдсэн мутант (starter тестээр) | Мөр | Алсан тест |
|---|---|---|
| ConditionalsBoundary: `age < 0` → `age <= 0` | 33 | T5 `basePrice(0) == 0` |
| ConditionalsBoundary: `age > 120` → `age >= 120` | 33 | T12 `basePrice(120) == 4000` |
| RemoveConditional: `age > 120` → `false` | 33 | T2 `basePrice(121)` exception |
| ConditionalsBoundary: `age <= 5` → `age < 5` | 36 | T6 `basePrice(5) == 0` |
| ConditionalsBoundary: `age <= 17` → `age < 17` | 39 | T8 `basePrice(17) == 5000` |
| ConditionalsBoundary: `age >= 65` → `age > 65` | 42 | T11 `basePrice(65) == 4000` |
| Math: `price * 120 / 100` → `price * 120 * 100` | 55 | T18 `finalPrice(30, true, 1) == 12000` (starter-ийн `weekendCostsMore` зөвхөн `>`-ийг шалгадаг тул давсан) |
| RemoveConditional: `groupSize >= 10` → `true` | 57 | T17 `finalPrice(30, false, 1) == 10000` |

Амьд үлдсэн 8 мутантын 5 нь яг **зааг** дээрх мутант байсан, өөрөөр хэлбэл BVA тест мутантыг ална гэсэн үг.
Илүү хатуу `ALL` mutator-оор ч (57 мутант) амьд үлдсэн нь байхгүй.

### PR #2-оор нэмсэн тест — `TicketPricingPropertyTest` (нэмэлт даалгавар (б))

Хүчинтэй муж жижиг (нас 0–120 × weekend × groupSize 1–30) тул бүрэн давтаж, хүчингүй мужид тогтмол seed-тэй санамсаргүй хайлт хийсэн:
P1 үр дүн ≥ 0 ба ≤ суурь·1.2; P2 бүлгийн үнэ ≤ ганц хүний үнэ; P3 weekend ≥ weekday; P4 10+ бүлгийн үнэ хэмжээнээс үл хамаарна;
P5/P6 санамсаргүй хүчингүй нас/бүлэг үргэлж exception. Score 100% хэвээр (алах мутант үлдээгүй).
Гэхдээ эдгээр 6 шинжийг **анхны алдаатай код** дээр ажиллуулахад бүгд ногоон гарсан. Шинжүүд нь "хэтэрхий буруу" үр дүнг барьдаг ч
5% ба 20%-ийн ялгаа, 6 ба 65 насны зааг шиг алдааг зөвхөн спецификациас тооцсон яг утгын BVA тест олсон.

## Дүгнэлт

Гурван алдаа бүгд BVA-аар баригдсан: 6 ба 65 насны off-by-one алдааг яг зааг утгууд (5/6, 64/65), 5%-ийн буруу тогтмолыг weekend-ийн яг утгыг шалгасан тест (12000) илрүүлсэн.
Starter-ийн 8 тест юу ч олоогүй, учир нь тэд ангиудын дундаас (3, 12, 30, 70 нас) утга авсан ба алдаа бүгд зааг дээр эсвэл тест шалгадаггүй хэмжээн дээр байсан.
`weekendCostsMore` тест зөвхөн "илүү үнэтэй" гэсэн чиглэлийг шалгасан тул 5% ч, 20% ч давна, энэ бол Лаб 11-ийн сул assert-ийн жишээ.
Мөрийн хамралт эхнээсээ 100% байсан ч энэ нь "мөр ажилласан" гэдгийг л хэлдэг, үр дүн нь зөв эсэхийг хэлдэггүй.
Mutation score нь харин тест өөрчлөлтийг барьж чадах эсэхийг хэмждэг тул 74% гарч, сохор цэг 8 байгааг шууд харуулсан, тэдний 5 нь яг заагийн мутант байв.
PR #1-ийн зааг тестүүд нэмэгдэхэд score 100% болсон нь EP/BVA дизайн ба mutation testing нэг асуудлыг хоёр талаас нь харж байгааг батлав.
Property тестүүд алдааг олоогүй нь шинж чанарын шалгалт нь яг утгын oracle-ыг орлохгүй, харин түүнийг нөхдөг гэдгийг харуулсан.
Мөн дизайн хийхэд "нэмэгдэл → хөнгөлөлт" дараалал одоогийн үнүүд дээр тестлэгдэх боломжгүй гэдгийг review-ийн үеэр олсон.
Бодит ажилд энэ урсгалыг шууд хэрэглэнэ: шаардлагаас тестээ эхэлж бичих, хамгаалагдсан main ба PR-аар улаан тестийг эхэлж харуулах, засварыг жижиг commit-оор хийх, хамралтын тоонд итгэлгүйгээр PIT-ээр тестийн чанарыг хэмжих.

## Локал ажиллуулах

```bash
mvn -B verify                                                # 3 хаалга: checkstyle + тест + хамралт(80%)
mvn -B test-compile org.pitest:pitest-maven:mutationCoverage # тайлан: target/pit-reports/index.html
```
