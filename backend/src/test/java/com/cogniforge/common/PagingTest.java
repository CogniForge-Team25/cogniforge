package com.cogniforge.common;

import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PagingTest {

    @Test
    void missingValuesUseTheDefaults() {
        Paging paging = Paging.of(null, null);
        assertThat(paging.limit()).isEqualTo(Paging.MAX_LIMIT);
        assertThat(paging.offset()).isZero();
    }

    @Test
    void limitAboveTheMaximumIsRejected() {
        assertThatThrownBy(() -> Paging.of(Paging.MAX_LIMIT + 1, 0))
                .isInstanceOf(ResponseStatusException.class);
    }

    @Test
    void zeroLimitIsRejected() {
        assertThatThrownBy(() -> Paging.of(0, 0)).isInstanceOf(ResponseStatusException.class);
    }

    @Test
    void negativeOffsetIsRejected() {
        assertThatThrownBy(() -> Paging.of(10, -1)).isInstanceOf(ResponseStatusException.class);
    }

    @Test
    void argsAppendLimitAndOffsetAfterTheQueryArguments() {
        Object[] args = new Paging(20, 40).args("x", 7L);
        assertThat(args).containsExactly("x", 7L, 20, 40);
    }
}