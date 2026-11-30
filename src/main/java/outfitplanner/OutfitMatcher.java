package outfitplanner;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

public class OutfitMatcher {
    private static final int WARM_DAY_HIGH = 65;
    private static final int COLD_DAY_HIGH = 45;
    private static final int JACKET_BELOW_HIGH = 55;
    private static final int RAIN_LIKELY_PERCENT = 50;

    private static final int LIGHT = 1;
    private static final int MEDIUM = 2;
    private static final int HEAVY = 3;

    public List<ClothingItem> choose(DailyForecast forecast, List<ClothingItem> wardrobe) {
        long high = Math.round(forecast.high());
        int targetWarmth = targetWarmth(high);

        List<ClothingItem> outfit = new ArrayList<>();
        closestWarmth(clean(wardrobe, Category.TOP), targetWarmth).ifPresent(outfit::add);
        closestWarmth(clean(wardrobe, Category.BOTTOM), targetWarmth).ifPresent(outfit::add);
        chooseJacket(forecast.rainChance(), high, targetWarmth, wardrobe).ifPresent(outfit::add);
        return outfit;
    }

    private int targetWarmth(long high) {
        if (high >= WARM_DAY_HIGH) {
            return LIGHT;
        }
        return high >= COLD_DAY_HIGH ? MEDIUM : HEAVY;
    }

    private Optional<ClothingItem> chooseJacket(int rainChance, long high, int targetWarmth,
            List<ClothingItem> wardrobe) {
        boolean cold = high < JACKET_BELOW_HIGH;
        if (rainChance >= RAIN_LIKELY_PERCENT) {
            Optional<ClothingItem> waterproof = closestWarmth(
                    clean(wardrobe, Category.JACKET).filter(ClothingItem::isWaterproof),
                    targetWarmth);
            if (waterproof.isPresent()) {
                return waterproof;
            }
        }
        return cold
                ? clean(wardrobe, Category.JACKET).max(Comparator.comparingInt(ClothingItem::warmth))
                : Optional.empty();
    }

    private Stream<ClothingItem> clean(List<ClothingItem> wardrobe, Category category) {
        return wardrobe.stream()
                .filter(item -> item.category() == category && item.isClean());
    }

    private Optional<ClothingItem> closestWarmth(Stream<ClothingItem> items, int target) {
        Comparator<ClothingItem> byDistance =
                Comparator.comparingInt(item -> Math.abs(item.warmth() - target));
        return items.min(byDistance.thenComparing(ClothingItem::warmth, Comparator.reverseOrder()));
    }
}