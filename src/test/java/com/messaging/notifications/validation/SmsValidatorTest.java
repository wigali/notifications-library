package com.messaging.notifications.validation;

import com.messaging.notifications.internal.validation.SmsValidator;
import com.messaging.notifications.model.SmsRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("SmsValidator")
class SmsValidatorTest {

    private SmsValidator validator;

    @BeforeEach
    void setUp() {
        validator = new SmsValidator();
    }

    @Nested
    @DisplayName("valid request")
    class ValidRequest {

        @Test
        void acceptsE164StyleNumberAndBody() {
            ValidationResult result = validator.validate(new SmsRequest("+15551234567", "Hello"));
            assertTrue(result.isValid());
            assertTrue(result.getErrors().isEmpty());
        }

        @Test
        void acceptsNumberWithoutPlus() {
            ValidationResult result = validator.validate(new SmsRequest("15551234567", "Hi"));
            assertTrue(result.isValid());
        }
    }

    @Nested
    @DisplayName("invalid request")
    class InvalidRequest {

        @Test
        void rejectsEmptyTo() {
            ValidationResult result = validator.validate(new SmsRequest("", "Body"));
            assertFalse(result.isValid());
            assertTrue(result.getErrors().stream().anyMatch(e -> e.toLowerCase().contains("to") || e.contains("required")));
        }

        @Test
        void rejectsInvalidPhoneFormat() {
            ValidationResult result = validator.validate(new SmsRequest("abc-def", "Body"));
            assertFalse(result.isValid());
            assertTrue(result.getErrors().stream().anyMatch(e -> e.contains("phone") || e.contains("Invalid")));
        }

        @Test
        void rejectsEmptyBody() {
            ValidationResult result = validator.validate(new SmsRequest("+15551234567", "  "));
            assertFalse(result.isValid());
            assertTrue(result.getErrors().stream().anyMatch(e -> e.contains("Body")));
        }
    }
}
