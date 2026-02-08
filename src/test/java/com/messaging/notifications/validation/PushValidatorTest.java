package com.messaging.notifications.validation;

import com.messaging.notifications.internal.validation.PushValidator;
import com.messaging.notifications.model.PushRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("PushValidator")
class PushValidatorTest {

    private PushValidator validator;

    @BeforeEach
    void setUp() {
        validator = new PushValidator();
    }

    @Nested
    @DisplayName("valid request")
    class ValidRequest {

        @Test
        void acceptsDeviceTokenTitleAndBody() {
            PushRequest request = PushRequest.builder("token123", "Title", "Body text").build();
            ValidationResult result = validator.validate(request);
            assertTrue(result.isValid());
            assertTrue(result.getErrors().isEmpty());
        }

        @Test
        void acceptsRequestWithData() {
            PushRequest request = PushRequest.builder("t", "T", "B").data(java.util.Map.of("k", "v")).build();
            ValidationResult result = validator.validate(request);
            assertTrue(result.isValid());
        }
    }

    @Nested
    @DisplayName("invalid request")
    class InvalidRequest {

        @Test
        void rejectsEmptyDeviceToken() {
            PushRequest request = PushRequest.builder("  ", "Title", "Body").build();
            ValidationResult result = validator.validate(request);
            assertFalse(result.isValid());
            assertTrue(result.getErrors().stream().anyMatch(e -> e.toLowerCase().contains("token") || e.contains("Device")));
        }

        @Test
        void rejectsEmptyTitle() {
            PushRequest request = PushRequest.builder("token", "", "Body").build();
            ValidationResult result = validator.validate(request);
            assertFalse(result.isValid());
            assertTrue(result.getErrors().stream().anyMatch(e -> e.contains("Title")));
        }

        @Test
        void rejectsEmptyBody() {
            PushRequest request = PushRequest.builder("token", "Title", "").build();
            ValidationResult result = validator.validate(request);
            assertFalse(result.isValid());
            assertTrue(result.getErrors().stream().anyMatch(e -> e.contains("Body")));
        }
    }
}
