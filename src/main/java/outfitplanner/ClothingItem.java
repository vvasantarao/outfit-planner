package outfitplanner;

public class ClothingItem {
    private static final int MIN_WARMTH = 1;
    private static final int MAX_WARMTH = 3;

    private String name;
    private Category category;
    // Object types stay null when a field is missing; int and boolean would silently become 0 or false.
    private Integer warmth;
    private Boolean waterproof;
    private Boolean clean;

    public boolean isValid() {
        return name != null && !name.isBlank()
                && category != null
                && warmth != null && warmth >= MIN_WARMTH && warmth <= MAX_WARMTH
                && waterproof != null
                && clean != null;
    }

    public String description() {
        return String.format("%s (%s, warmth %d, %s, %s)",
                name, category, warmth,
                waterproof ? "waterproof" : "not waterproof",
                clean ? "clean" : "dirty");
    }
}