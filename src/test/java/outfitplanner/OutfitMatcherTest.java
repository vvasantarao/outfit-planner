package outfitplanner;

import static org.junit.Assert.assertEquals;

import com.google.gson.Gson;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;
import org.junit.Test;

public class OutfitMatcherTest {
    private final ClothingItem tee = item("Tee", "TOP", 1, false, true);
    private final ClothingItem sweater = item("Sweater", "TOP", 3, false, true);
    private final ClothingItem shorts = item("Shorts", "BOTTOM", 1, false, true);
    private final ClothingItem sweatpants = item("Sweatpants", "BOTTOM", 3, false, true);
    private final ClothingItem rainJacket = item("Rain jacket", "JACKET", 1, true, true);
    private final ClothingItem coat = item("Coat", "JACKET", 3, false, true);
    private final List<ClothingItem> wardrobe =
            List.of(tee, sweater, shorts, sweatpants, rainJacket, coat);

    @Test
    public void hotDryDayGetsLightClothesAndNoJacket() {
        assertOutfit("Tee, Shorts", 80, 0, wardrobe);
    }

    @Test
    public void coldDryDayGetsWarmClothesAndWarmestJacket() {
        assertOutfit("Sweater, Sweatpants, Coat", 40, 0, wardrobe);
    }

    @Test
    public void rainyDayGetsWaterproofJacketEvenWhenCold() {
        assertOutfit("Sweater, Sweatpants, Rain jacket", 40, 90, wardrobe);
    }

    @Test
    public void coldRainyDayFallsBackToWarmJacketWhenRainJacketIsDirty() {
        rainJacket.markDirty();
        assertOutfit("Sweater, Sweatpants, Coat", 40, 90, wardrobe);
    }

    @Test
    public void dirtyClothesAreNeverChosen() {
        sweater.markDirty();
        assertOutfit("Tee, Sweatpants, Coat", 40, 0, wardrobe);
    }

    @Test
    public void emptyWardrobeGivesEmptyOutfit() {
        assertOutfit("", 40, 90, List.of());
    }

    @Test
    public void warnsWhenNeededRainJacketIsInTheWash() {
        rainJacket.markDirty();
        assertWarnings(List.of("rain likely, but in the wash: Rain jacket"),
                60, 90, List.of(tee, shorts), List.of(rainJacket));
    }

    @Test
    public void warnsAboutMissingAndPoorlyMatchedClothes() {
        assertWarnings(List.of("no clean top", "Shorts: poor match for this temperature",
                        "cold day, but no clean jacket"),
                40, 0, List.of(shorts), wardrobe);
    }

    @Test
    public void suitableOutfitHasNoWarnings() {
        assertWarnings(List.of(), 80, 0, List.of(tee, shorts), wardrobe);
    }

    @Test
    public void namesTheNeededTopThatWillNotBeCleanInTime() {
        sweater.markDirty();
        assertWarnings(List.of(
                        "Tee: poor match for this temperature (won't be clean in time: Sweater)"),
                40, 0, List.of(tee, sweatpants, coat), wardrobe);
    }

    private void assertWarnings(List<String> expected, double high, int rainChance,
            List<ClothingItem> outfit, List<ClothingItem> clothes) {
        DailyForecast forecast =
                new DailyForecast(LocalDate.of(2026, 1, 1), high, high - 10, rainChance);
        assertEquals(expected, new OutfitWarnings().check(forecast, outfit, clothes));
    }

    private void assertOutfit(String expected, double high, int rainChance,
            List<ClothingItem> clothes) {
        DailyForecast forecast =
                new DailyForecast(LocalDate.of(2026, 1, 1), high, high - 10, rainChance);
        String actual = new OutfitMatcher().choose(forecast, clothes).stream()
                .map(ClothingItem::name)
                .collect(Collectors.joining(", "));
        assertEquals(expected, actual);
    }

    private static ClothingItem item(String name, String category, int warmth,
            boolean waterproof, boolean clean) {
        String json = String.format(
                "{\"name\":\"%s\",\"category\":\"%s\",\"warmth\":%d,\"waterproof\":%b,\"clean\":%b}",
                name, category, warmth, waterproof, clean);
        return new Gson().fromJson(json, ClothingItem.class);
    }
}