package com.example;

import com.example.controllers.ValidationUtils;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;

public class ValidationTest {
    
    @Test
    public void testEmailValidation() {
        // Valid emails
        assertTrue(ValidationUtils.isValidEmail("test@example.com"));
        assertTrue(ValidationUtils.isValidEmail("user.name@domain.co.uk"));
        assertTrue(ValidationUtils.isValidEmail("user+tag@example.org"));
        
        // Invalid emails
        assertFalse(ValidationUtils.isValidEmail(null));
        assertFalse(ValidationUtils.isValidEmail(""));
        assertFalse(ValidationUtils.isValidEmail("   "));
        assertFalse(ValidationUtils.isValidEmail("invalid-email"));
        assertFalse(ValidationUtils.isValidEmail("@example.com"));
        assertFalse(ValidationUtils.isValidEmail("user@"));
        assertFalse(ValidationUtils.isValidEmail("user@domain"));
    }
    
    @Test
    public void testUsernameValidation() {
        // Valid usernames
        assertTrue(ValidationUtils.isValidUsername("user123"));
        assertTrue(ValidationUtils.isValidUsername("test_user"));
        assertTrue(ValidationUtils.isValidUsername("abc"));
        assertTrue(ValidationUtils.isValidUsername("a1234567890123456789"));
        
        // Invalid usernames
        assertFalse(ValidationUtils.isValidUsername(null));
        assertFalse(ValidationUtils.isValidUsername(""));
        assertFalse(ValidationUtils.isValidUsername("   "));
        assertFalse(ValidationUtils.isValidUsername("ab")); // too short
        assertFalse(ValidationUtils.isValidUsername("a12345678901234567890")); // too long
        assertFalse(ValidationUtils.isValidUsername("user@123")); // invalid character
        assertFalse(ValidationUtils.isValidUsername("user name")); // space
        assertFalse(ValidationUtils.isValidUsername("user-name")); // dash
    }
    
    @Test
    public void testNotEmptyValidation() {
        // Valid non-empty strings
        assertTrue(ValidationUtils.isNotEmpty("test"));
        assertTrue(ValidationUtils.isNotEmpty("  test  "));
        assertTrue(ValidationUtils.isNotEmpty("a"));
        
        // Invalid empty strings
        assertFalse(ValidationUtils.isNotEmpty(null));
        assertFalse(ValidationUtils.isNotEmpty(""));
        assertFalse(ValidationUtils.isNotEmpty("   "));
    }
    
    @Test
    public void testDateValidation() {
        // Valid dates
        assertTrue(ValidationUtils.isValidDate("2023-12-25 14:30:00"));
        assertTrue(ValidationUtils.isValidDate("2024-01-01 00:00:00"));
        assertTrue(ValidationUtils.isValidDate("2023-06-15 23:59:59"));
        
        // Invalid dates
        assertFalse(ValidationUtils.isValidDate(null));
        assertFalse(ValidationUtils.isValidDate(""));
        assertFalse(ValidationUtils.isValidDate("   "));
        assertFalse(ValidationUtils.isValidDate("invalid-date"));
        assertFalse(ValidationUtils.isValidDate("2023-13-01 00:00:00")); // invalid month
        assertFalse(ValidationUtils.isValidDate("2023-12-32 00:00:00")); // invalid day
        assertFalse(ValidationUtils.isValidDate("2023-12-25 25:00:00")); // invalid hour
        assertFalse(ValidationUtils.isValidDate("2023/12/25 14:30:00")); // wrong format
        assertFalse(ValidationUtils.isValidDate("25-12-2023 14:30:00")); // wrong format
    }
    
    @Test
    public void testDateParsing() {
        // Valid date parsing
        LocalDateTime parsedDate = ValidationUtils.parseDate("2023-12-25 14:30:00");
        assertNotNull(parsedDate);
        assertEquals(2023, parsedDate.getYear());
        assertEquals(12, parsedDate.getMonthValue());
        assertEquals(25, parsedDate.getDayOfMonth());
        assertEquals(14, parsedDate.getHour());
        assertEquals(30, parsedDate.getMinute());
        assertEquals(0, parsedDate.getSecond());
        
        // Invalid date parsing
        assertNull(ValidationUtils.parseDate(null));
        assertNull(ValidationUtils.parseDate(""));
        assertNull(ValidationUtils.parseDate("invalid-date"));
    }
    
    @Test
    public void testDateFormatting() {
        LocalDateTime testDate = LocalDateTime.of(2023, 12, 25, 14, 30, 45);
        String formattedDate = ValidationUtils.formatDate(testDate);
        assertEquals("2023-12-25 14:30:45", formattedDate);
        
        assertNull(ValidationUtils.formatDate(null));
    }
    
    @Test
    public void testLengthValidation() {
        // Valid length
        assertTrue(ValidationUtils.isValidLength("test", 3, 10));
        assertTrue(ValidationUtils.isValidLength("hello", 1, 10));
        assertTrue(ValidationUtils.isValidLength("a", 1, 5));
        assertTrue(ValidationUtils.isValidLength("12345", 5, 5));
        
        // Invalid length
        assertFalse(ValidationUtils.isValidLength(null, 1, 10));
        assertFalse(ValidationUtils.isValidLength("", 1, 10));
        assertFalse(ValidationUtils.isValidLength("ab", 3, 10)); // too short
        assertFalse(ValidationUtils.isValidLength("12345678901", 3, 10)); // too long
    }
    
    @Test
    public void testValidationErrorMessage() {
        String message = ValidationUtils.getValidationErrorMessage("Title", "cannot be empty");
        assertEquals("Error in Title: cannot be empty", message);
        
        message = ValidationUtils.getValidationErrorMessage("Email", "invalid format");
        assertEquals("Error in Email: invalid format", message);
    }
    
    @Test
    public void testComplexValidationScenarios() {
        // Test edge cases
        assertTrue(ValidationUtils.isNotEmpty("a"));
        assertTrue(ValidationUtils.isValidLength("a", 1, 1));
        
        assertFalse(ValidationUtils.isNotEmpty(""));
        assertFalse(ValidationUtils.isValidLength("", 1, 10));
        
        // Test boundary conditions
        assertTrue(ValidationUtils.isValidUsername("abc")); // minimum length
        assertTrue(ValidationUtils.isValidUsername("a1234567890123456789")); // maximum length
        
        assertFalse(ValidationUtils.isValidUsername("ab")); // below minimum
        assertFalse(ValidationUtils.isValidUsername("a12345678901234567890")); // above maximum
        
        // Test date edge cases
        assertTrue(ValidationUtils.isValidDate("2023-01-01 00:00:00"));
        assertTrue(ValidationUtils.isValidDate("2023-12-31 23:59:59"));
        
        assertFalse(ValidationUtils.isValidDate("2023-00-01 00:00:00")); // month 0
        assertFalse(ValidationUtils.isValidDate("2023-13-01 00:00:00")); // month 13
        assertFalse(ValidationUtils.isValidDate("2023-01-00 00:00:00")); // day 0
        assertFalse(ValidationUtils.isValidDate("2023-01-32 00:00:00")); // day 32
    }
}
