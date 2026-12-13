package com.smarthomemanager.app.core.result;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class ResourceTest {

    @Test
    public void loadingState_setsCorrectFlags() {
        Resource<String> res = Resource.loading("cached");
        assertTrue(res.isLoading());
        assertEquals("cached", res.getData());
        assertNull(res.getMessage());
    }

    @Test
    public void successState_setsCorrectFlags() {
        Resource<Integer> res = Resource.success(42);
        assertTrue(res.isSuccess());
        assertEquals(Integer.valueOf(42), res.getData());
    }

    @Test
    public void errorState_preservesMessageAndFallbackData() {
        Resource<String> res = Resource.error("Network failure", "fallback");
        assertTrue(res.isError());
        assertEquals("Network failure", res.getMessage());
        assertEquals("fallback", res.getData());
    }
}
