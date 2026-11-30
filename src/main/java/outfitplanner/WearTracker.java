package outfitplanner;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class WearTracker {
    private final List<ClothingItem> wardrobe;
    private final LaundrySchedule schedule;

    public WearTracker(List<ClothingItem> wardrobe, LaundrySchedule schedule) {
        this.wardrobe = wardrobe;
        this.schedule = schedule;
    }

    public List<ClothingItem> wearOn(LocalDate date) {
        if (schedule.isLaundryDay(date)) {
            wardrobe.forEach(ClothingItem::markClean);
        }
        List<ClothingItem> outfit = chooseOutfit();
        outfit.forEach(ClothingItem::markDirty);
        return outfit;
    }

    private List<ClothingItem> chooseOutfit() {
        List<ClothingItem> outfit = new ArrayList<>();
        for (Category category : List.of(Category.TOP, Category.BOTTOM)) {
            wardrobe.stream()
                    .filter(item -> item.category() == category && item.isClean())
                    .findFirst()
                    .ifPresent(outfit::add);
        }
        return outfit;
    }
}