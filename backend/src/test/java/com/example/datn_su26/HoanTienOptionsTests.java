package com.example.datn_su26;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.datn_su26.util.HoanTienOptions;
import org.junit.jupiter.api.Test;

class HoanTienOptionsTests {

    @Test
    void missingRefundMethodIsInvalidInsteadOfThrowingAnException() {
        assertThat(HoanTienOptions.isValidMethod(null)).isFalse();
    }
}
