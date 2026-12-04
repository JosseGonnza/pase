package io.github.jossegonnza.pase.costing;

import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.assertj.core.api.Assertions.assertThat;

class EmojiFamilyTest {

    @Test
    void everyEmojiBelongsToASingleFamily() {
        assertThat(Arrays.stream(EmojiFamily.values()).flatMap(family -> family.emojis().stream()))
                .doesNotHaveDuplicates();
    }
}
