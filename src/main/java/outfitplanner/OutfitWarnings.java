package outfitplanner;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public class OutfitWarnings {
    private static final int POOR_MATCH_GAP = 2;

    public List<String> check(DailyForecast forecast, List<ClothingItem> outfit,
            List<ClothingItem> wardrobe) {
        WeatherNeeds needs = WeatherNeeds.from(forecast);
        List<String> warnings = new ArrayList<>();
        checkPiece(Category.TOP, needs, outfit, wardrobe, warnings);
        checkPiece(Category.BOTTOM, needs, outfit, wardrobe, warnings);

        if (needs.needsWaterproof() && outfit.stream().noneMatch(this::isRainJacket)) {
            warnings.add(missingRainJacket(wardrobe));
        }
        if (needs.needsJacket() && find(outfit, Category.JACKET).isEmpty()) {
            warnings.add("cold day, but no clean jacket");
        }
        return warnings;
    }

    private void checkPiece(Category category, WeatherNeeds needs, List<ClothingItem> outfit,
            List<ClothingItem> wardrobe, List<String> warnings) {
        Optional<ClothingItem> piece = find(outfit, category);
        if (piece.isEmpty()) {
            warnings.add("no clean " + category.name().toLowerCase(Locale.ROOT)
                    + notCleanInTime(category, needs.warmth(), wardrobe));
        } else if (Math.abs(piece.get().warmth() - needs.warmth()) >= POOR_MATCH_GAP) {
            warnings.add(piece.get().name() + ": poor match for this temperature"
                    + notCleanInTime(category, needs.warmth(), wardrobe));
        }
    }

    private String notCleanInTime(Category category, int warmth, List<ClothingItem> wardrobe) {
        String needed = dirtyNames(wardrobe,
                item -> item.category() == category && item.warmth() == warmth);
        return needed.isEmpty() ? "" : " (won't be clean in time: " + needed + ")";
    }

    private String missingRainJacket(List<ClothingItem> wardrobe) {
        String inTheWash = dirtyNames(wardrobe, this::isRainJacket);
        return inTheWash.isEmpty()
                ? "rain likely, but you have no waterproof jacket"
                : "rain likely, but in the wash: " + inTheWash;
    }

    private String dirtyNames(List<ClothingItem> wardrobe, Predicate<ClothingItem> wanted) {
        return wardrobe.stream()
                .filter(wanted.and(item -> !item.isClean()))
                .map(ClothingItem::name)
                .collect(Collectors.joining(", "));
    }

    private boolean isRainJacket(ClothingItem item) {
        return item.category() == Category.JACKET && item.isWaterproof();
    }

    private Optional<ClothingItem> find(List<ClothingItem> items, Category category) {
        return items.stream().filter(item -> item.category() == category).findFirst();
    }
}
