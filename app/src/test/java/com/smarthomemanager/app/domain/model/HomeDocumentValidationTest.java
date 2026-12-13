package com.smarthomemanager.app.domain.model;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class HomeDocumentValidationTest {

    @Test
    public void mimeTypeValidation_allowsPdfAndImagesOnly() {
        assertTrue(HomeDocument.isAllowedMimeType("application/pdf"));
        assertTrue(HomeDocument.isAllowedMimeType("image/jpeg"));
        assertTrue(HomeDocument.isAllowedMimeType("image/png"));
        assertFalse(HomeDocument.isAllowedMimeType("application/x-msdownload"));
        assertFalse(HomeDocument.isAllowedMimeType(null));
    }
}
