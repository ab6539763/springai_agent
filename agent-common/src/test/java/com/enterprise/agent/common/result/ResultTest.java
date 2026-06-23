package com.enterprise.agent.common.result;

import com.enterprise.agent.common.enums.ErrorCode;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ResultTest {

    @Test
    void shouldBuildSuccessResult() {
        Result<String> result = Result.success("ok");
        assertTrue(result.isSuccess());
        assertEquals(ErrorCode.SUCCESS.getCode(), result.getCode());
        assertEquals("ok", result.getData());
        assertEquals(ErrorCode.SUCCESS.getMessage(), result.getMessage());
    }

    @Test
    void shouldBuildFailResult() {
        Result<Void> result = Result.fail(ErrorCode.BAD_REQUEST);
        assertFalse(result.isSuccess());
        assertEquals(ErrorCode.BAD_REQUEST.getCode(), result.getCode());
    }
}
