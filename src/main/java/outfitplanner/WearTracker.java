package outfitplanner;

import java.util.List;

public class WearTracker {
    private final List<ClothingItem> wardrobe;
    private final LaundrySchedule schedule;
    private final OutfitMatcher matcher = new OutfitMatcher();

    public WearTracker(List<ClothingItem> wardrobe, LaundrySchedule schedule) {
        this.wardrobe = wardrobe;
        this.schedule = schedule;
    }

    public List<ClothingItem> wearOn(DailyForecast forecast) {
        if (schedule.isLaundryDay(forecast.date())) {
            wardrobe.forEach(ClothingItem::markClean);
        }
        List<ClothingItem> outfit = matcher.choose(forecast, wardrobe);
        outfit.stream()
                .filter(item -> item.category() != Category.JACKET)
                .forEach(ClothingItem::markDirty);
        return outfit;
    }
}