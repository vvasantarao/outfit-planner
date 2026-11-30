package outfitplanner;

public class ClothingItem {
    private static final int MIN_WARMTH = 1;
    private static final int MAX_WARMTH = 3;

    private String name;
    private Category category;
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

    public String name() {
        return name;
    }

    public Category category() {
        return category;
    }


    public int warmth() {
        return warmth;
    }

    public boolean isWaterproof() {
        return waterproof;
    }


    public boolean isClean() {
        return clean;
    }

    public void markClean() {
        clean = true;
    }

    public void markDirty() {
        clean = false;
    }
}