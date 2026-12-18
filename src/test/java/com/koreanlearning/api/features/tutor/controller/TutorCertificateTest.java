package com.koreanlearning.api.features.tutor.controller;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.server.ResponseStatusException;

class TutorCertificateTest {
    @Test
    void acceptsPngAndJpegBySignature() {
        var png = new MockMultipartFile("file", "certificate.png", "image/png", new byte[]{(byte) 0x89, 'P', 'N', 'G', 13, 10, 26, 10});
        var jpeg = new MockMultipartFile("file", "certificate.jpg", "image/jpeg", new byte[]{(byte) 0xff, (byte) 0xd8, (byte) 0xff});
        assertEquals("image/png", TutorApplicationController.certificateFile(png).type());
        assertEquals("image/jpeg", TutorApplicationController.certificateFile(jpeg).type());
    }

    @Test
    void rejectsSpoofedAndOversizedFiles() {
        var spoofed = new MockMultipartFile("file", "certificate.png", "image/png", "%PDF-1.7".getBytes());
        var oversized = new MockMultipartFile("file", "certificate.pdf", "application/pdf", new byte[5 * 1024 * 1024 + 1]);
        assertThrows(ResponseStatusException.class, () -> TutorApplicationController.certificateFile(spoofed));
        assertThrows(ResponseStatusException.class, () -> TutorApplicationController.certificateFile(oversized));
    }
}
