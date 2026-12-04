package io.github.jossegonnza.pase.costing;

import java.util.List;

public record EmojiFamilyView(EmojiFamily family, List<String> emojis) {

    static List<EmojiFamilyView> all() {
        return List.of(EmojiFamily.values()).stream()
                .map(family -> new EmojiFamilyView(family, family.emojis()))
                .toList();
    }
}
