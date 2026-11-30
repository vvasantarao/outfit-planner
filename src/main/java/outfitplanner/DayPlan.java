package outfitplanner;

import java.util.List;

public record DayPlan(List<ClothingItem> outfit, List<String> warnings) {
}