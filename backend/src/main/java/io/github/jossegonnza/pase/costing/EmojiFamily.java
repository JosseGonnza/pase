package io.github.jossegonnza.pase.costing;

import java.util.Arrays;
import java.util.List;

public enum EmojiFamily {

    VEGETABLES("🍅", "🍆", "🥑", "🥒", "🥕", "🥔", "🌽", "🌶️", "🫑", "🥦", "🥬", "🧄", "🧅", "🍄", "🫒", "🍠"),
    FRUIT("🍎", "🍏", "🍐", "🍊", "🍋", "🍌", "🍉", "🍇", "🍓", "🫐", "🍈", "🍒", "🍑", "🥭", "🍍", "🥥", "🥝"),
    HERBS_NUTS_SEEDS("🌿", "🍃", "🌱", "🌾", "🌻", "🌰", "🥜"),
    MEAT("🥩", "🍖", "🍗", "🥓", "🌭", "🐖", "🐄", "🐑", "🐓", "🦃", "🦆", "🐇"),
    FISH_SEAFOOD("🐟", "🐠", "🦈", "🐙", "🦑", "🦐", "🦞", "🦀", "🦪", "🐚", "🍤"),
    DAIRY_EGGS("🥛", "🧀", "🧈", "🥚", "🍳", "🍦"),
    BAKERY_GRAINS("🍞", "🥖", "🥐", "🫓", "🥨", "🥯", "🍪", "🍚", "🍝", "🍜", "🥟"),
    PANTRY("🧂", "🍯", "🍬", "🍫", "🥫", "💧", "🧊"),
    DRINKS("☕", "🍵", "🍷", "🍺", "🍶", "🥃", "🍾", "🧃");

    private final List<String> emojis;

    EmojiFamily(String... emojis) {
        this.emojis = List.of(emojis);
    }

    public List<String> emojis() {
        return emojis;
    }

    public static boolean isAllowed(String emoji) {
        return Arrays.stream(values()).anyMatch(family -> family.emojis.contains(emoji));
    }
}
