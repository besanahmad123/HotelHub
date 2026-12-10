package edu.najah.model;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

public class EmailTest {

    
    @Test
    public void testValidEmail() {
        Email email = new Email("  Sara@Gmail.COM ");
        assertEquals("Sara@Gmail.COM", email.getValue());
    }

    @Test
    public void testInvalidEmail() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Email("sara-gmail.com");
        });
    }

    @Test
    public void testEmptyEmail() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Email("");
        });
    }

    @Test
    public void testSameEmailsAreEqual() {
        Email first = new Email("ali@yahoo.com");
        Email second = new Email("ALI@YAHOO.COM");
        assertEquals(first, second);
    }
}