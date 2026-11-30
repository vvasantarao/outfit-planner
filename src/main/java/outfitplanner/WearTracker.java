package outfitplanner;

import java.util.List;

public class WearTracker {
    private final List<ClothingItem> wardrobe;
    private final LaundrySchedule schedule;
    private final OutfitMatcher matcher = new OutfitMatcher();
    private final OutfitWarnings warnings = new OutfitWarnings();

    public WearTracker(List<ClothingItem> wardrobe, LaundrySchedule schedule) {
        this.wardrobe = wardrobe;
        this.schedule = schedule;
    }

    public DayPlan wearOn(DailyForecast forecast) {
        if (schedule.isLaundryDay(forecast.date())) {
            wardrobe.forEach(ClothingItem::markClean);
        }
        List<ClothingItem> outfit = matcher.choose(forecast, wardrobe);
        List<String> problems = warnings.check(forecast, outfit, wardrobe);
        outfit.stream()
                .filter(item -> item.category() != Category.JACKET)
                .forEach(ClothingItem::markDirty);
        return new DayPlan(outfit, problems);
    }
}