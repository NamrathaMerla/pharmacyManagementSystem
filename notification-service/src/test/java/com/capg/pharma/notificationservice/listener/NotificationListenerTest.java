package com.capg.pharma.notificationservice.listener;

import com.capg.pharma.notificationservice.dto.NotificationRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/*
 * NotificationListenerTest Class
 *
 * Unit tests for NotificationListener.
 * JavaMailSender is mocked so no real emails are sent during tests.
 *
 * Created By: Namratha
 * Date: 30-03-2026
 */
@ExtendWith(MockitoExtension.class)
class NotificationListenerTest {

    @Mock
    JavaMailSender mailSender;

    @InjectMocks
    NotificationListener notificationListener;

    /* Method: handleNotification_sendsEmail
     * Description: Verifies that a valid notification triggers mailSender.send().
     */
    @Test
    void handleNotification_sendsEmail() {
        ReflectionTestUtils.setField(notificationListener, "fromEmail", "test@gmail.com");

        NotificationRequest req = new NotificationRequest();
        req.setRecipientEmail("user@example.com");
        req.setSubject("Order Placed");
        req.setMessage("Your order has been placed");
        req.setType("ORDER_PLACED");

        doNothing().when(mailSender).send(any(SimpleMailMessage.class));

        assertDoesNotThrow(() -> notificationListener.handleNotification(req));
        verify(mailSender, times(1)).send(any(SimpleMailMessage.class));
    }

    /* Method: handleNotification_doesNotThrowOnMailFailure
     * Description: Verifies that a mail send failure is caught and doesn't crash the listener.
     */
    @Test
    void handleNotification_doesNotThrowOnMailFailure() {
        ReflectionTestUtils.setField(notificationListener, "fromEmail", "test@gmail.com");

        NotificationRequest req = new NotificationRequest();
        req.setRecipientEmail("user@example.com");
        req.setSubject("Order Placed");
        req.setMessage("Your order has been placed");
        req.setType("ORDER_PLACED");

        doThrow(new RuntimeException("SMTP connection failed")).when(mailSender).send(any(SimpleMailMessage.class));

        // Should not throw — email failure is non-critical
        assertDoesNotThrow(() -> notificationListener.handleNotification(req));
    }
}
