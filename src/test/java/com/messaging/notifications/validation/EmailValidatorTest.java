package com.messaging.notifications.validation;

import com.messaging.notifications.internal.validation.EmailValidator;
import com.messaging.notifications.model.EmailRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("EmailValidator")
class EmailValidatorTest {

    private EmailValidator validator;

    @BeforeEach
    void setUp() {
        validator = new EmailValidator();
    }

    @Nested
    @DisplayName("valid request")
    class ValidRequest {

        @Test
        void acceptsValidEmailWithSubjectAndBody() {
            EmailRequest request = EmailRequest.builder("user@example.com", "Subject", "Body text").build();
            ValidationResult result = validator.validate(request);
            assertTrue(result.isValid());
            assertTrue(result.getErrors().isEmpty());
        }

        @Test
        void acceptsValidEmailWithFrom() {
            EmailRequest request = EmailRequest.builder("to@example.com", "Subj", "Body")
                    .from("from@example.com")
                    .build();
            ValidationResult result = validator.validate(request);
            assertTrue(result.isValid());
        }
    }

    @Nested
    @DisplayName("invalid request")
    class InvalidRequest {

        @Test
        void rejectsInvalidEmailFormat() {
            EmailRequest request = EmailRequest.builder("not-an-email", "Subject", "Body").build();
            ValidationResult result = validator.validate(request);
            assertFalse(result.isValid());
            assertFalse(result.getErrors().isEmpty());
            assertTrue(result.getErrors().stream().anyMatch(e -> e.contains("Invalid email")));
        }

        @Test
        void rejectsEmptySubject() {
            EmailRequest request = EmailRequest.builder("user@example.com", "  ", "Body").build();
            ValidationResult result = validator.validate(request);
            assertFalse(result.isValid());
            assertTrue(result.getErrors().stream().anyMatch(e -> e.contains("Subject")));
        }

        @Test
        void rejectsEmptyBody() {
            EmailRequest request = EmailRequest.builder("user@example.com", "Subject", "").build();
            ValidationResult result = validator.validate(request);
            assertFalse(result.isValid());
            assertTrue(result.getErrors().stream().anyMatch(e -> e.contains("Body")));
        }

        @Test
        void rejectsInvalidFromAddress() {
            EmailRequest request = EmailRequest.builder("to@example.com", "Subj", "Body")
                    .from("bad-from")
                    .build();
            ValidationResult result = validator.validate(request);
            assertFalse(result.isValid());
            assertTrue(result.getErrors().stream().anyMatch(e -> e.contains("from")));
        }
    }
}
