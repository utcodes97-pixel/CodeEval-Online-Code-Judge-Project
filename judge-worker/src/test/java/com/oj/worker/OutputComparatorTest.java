package com.oj.worker;

import com.oj.worker.service.OutputComparator;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class OutputComparatorTest {

    private final OutputComparator comparator = new OutputComparator();

    @Test
    void ignoresTrailingWhitespaceAndNewlines() {
        assertThat(comparator.matches("5\n", "5")).isTrue();
        assertThat(comparator.matches("hello  ", "hello")).isTrue();
        assertThat(comparator.matches("1\n2\n3\n\n", "1\n2\n3")).isTrue();
    }

    @Test
    void normalizesCarriageReturns() {
        assertThat(comparator.matches("a\r\nb", "a\nb")).isTrue();
    }

    @Test
    void detectsRealDifferences() {
        assertThat(comparator.matches("5", "6")).isFalse();
        assertThat(comparator.matches("1 2 3", "1 2")).isFalse();
    }
}
