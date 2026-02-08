package com.messaging.notifications.internal;

import com.messaging.notifications.channel.NotificationChannel;
import com.messaging.notifications.model.EmailRequest;
import com.messaging.notifications.model.NotificationResult;
import com.messaging.notifications.model.PushRequest;
import com.messaging.notifications.model.ResultStatus;
import com.messaging.notifications.model.SmsRequest;
import com.messaging.notifications.validation.ValidationResult;
import com.messaging.notifications.validation.Validator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("DefaultNotificationService")
class DefaultNotificationServiceTest {

    @Mock
    private Validator<EmailRequest> emailValidator;
    @Mock
    private NotificationChannel emailChannel;
    @Mock
    private Validator<SmsRequest> smsValidator;
    @Mock
    private NotificationChannel smsChannel;
    @Mock
    private Validator<PushRequest> pushValidator;
    @Mock
    private NotificationChannel pushChannel;

    private DefaultNotificationService service;

    @BeforeEach
    void setUp() {
        service = new DefaultNotificationService(
                emailValidator, emailChannel,
                smsValidator, smsChannel,
                pushValidator, pushChannel);
    }

    @Nested
    @DisplayName("sendEmail")
    class SendEmail {

        @Test
        void returnsValidationErrorWhenValidatorFails() {
            EmailRequest request = EmailRequest.builder("a@b.com", "Subj", "Body").build();
            when(emailValidator.validate(request)).thenReturn(ValidationResult.invalid("Invalid email"));

            NotificationResult result = service.sendEmail(request);

            assertEquals(ResultStatus.VALIDATION_ERROR, result.getStatus());
            assertFalse(result.isSuccess());
            verify(emailValidator).validate(request);
            verify(emailChannel, never()).send(any());
        }

        @Test
        void delegatesToChannelWhenValidationPasses() {
            EmailRequest request = EmailRequest.builder("a@b.com", "Subj", "Body").build();
            when(emailValidator.validate(request)).thenReturn(ValidationResult.valid());
            when(emailChannel.send(request)).thenReturn(NotificationResult.success("id-1"));

            NotificationResult result = service.sendEmail(request);

            assertTrue(result.isSuccess());
            assertEquals("id-1", result.getExternalId());
            verify(emailValidator).validate(request);
            verify(emailChannel).send(request);
        }
    }

    @Nested
    @DisplayName("sendSms")
    class SendSms {

        @Test
        void returnsValidationErrorWhenValidatorFails() {
            SmsRequest request = new SmsRequest("+15551234567", "Hi");
            when(smsValidator.validate(request)).thenReturn(ValidationResult.invalid("Invalid phone"));

            NotificationResult result = service.sendSms(request);

            assertEquals(ResultStatus.VALIDATION_ERROR, result.getStatus());
            verify(smsChannel, never()).send(any());
        }

        @Test
        void delegatesToChannelWhenValidationPasses() {
            SmsRequest request = new SmsRequest("+15551234567", "Hi");
            when(smsValidator.validate(request)).thenReturn(ValidationResult.valid());
            when(smsChannel.send(request)).thenReturn(NotificationResult.success("SM123"));

            NotificationResult result = service.sendSms(request);

            assertTrue(result.isSuccess());
            verify(smsChannel).send(request);
        }
    }

    @Nested
    @DisplayName("sendPush")
    class SendPush {

        @Test
        void returnsValidationErrorWhenValidatorFails() {
            PushRequest request = PushRequest.builder("token", "Title", "Body").build();
            when(pushValidator.validate(request)).thenReturn(ValidationResult.invalid("Missing field"));

            NotificationResult result = service.sendPush(request);

            assertEquals(ResultStatus.VALIDATION_ERROR, result.getStatus());
            verify(pushChannel, never()).send(any());
        }

        @Test
        void delegatesToChannelWhenValidationPasses() {
            PushRequest request = PushRequest.builder("token", "Title", "Body").build();
            when(pushValidator.validate(request)).thenReturn(ValidationResult.valid());
            when(pushChannel.send(request)).thenReturn(NotificationResult.success("msg-1"));

            NotificationResult result = service.sendPush(request);

            assertTrue(result.isSuccess());
            verify(pushChannel).send(request);
        }
    }
}
