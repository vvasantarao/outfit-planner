package outfitplanner;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

public class OutfitMatcher {

    public List<ClothingItem> choose(DailyForecast forecast, List<ClothingItem> wardrobe) {
        WeatherNeeds needs = WeatherNeeds.from(forecast);

        List<ClothingItem> outfit = new ArrayList<>();
        closestWarmth(clean(wardrobe, Category.TOP), needs.warmth()).ifPresent(outfit::add);
        closestWarmth(clean(wardrobe, Category.BOTTOM), needs.warmth()).ifPresent(outfit::add);
        chooseJacket(needs, wardrobe).ifPresent(outfit::add);
        return outfit;
    }

    private Optional<ClothingItem> chooseJacket(WeatherNeeds needs, List<ClothingItem> wardrobe) {
        if (needs.needsWaterproof()) {
            Optional<ClothingItem> waterproof = closestWarmth(
                    clean(wardrobe, Category.JACKET).filter(ClothingItem::isWaterproof),
                    needs.warmth());
            if (waterproof.isPresent()) {
                return waterproof;
            }
        }
        return needs.needsJacket()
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