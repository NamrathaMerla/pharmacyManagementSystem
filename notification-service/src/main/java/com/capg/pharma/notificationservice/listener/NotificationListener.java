package com.capg.pharma.notificationservice.listener;

import com.capg.pharma.notificationservice.config.RabbitMQConfig;
import com.capg.pharma.notificationservice.dto.NotificationRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

/*
 * NotificationListener Class
 *
 * RabbitMQ message listener that consumes notification events and sends
 * real emails via Gmail SMTP using JavaMailSender.
 * Triggered when order-service publishes an ORDER_PLACED event.
 * If email sending fails, the error is logged but does not crash the service.
 *
 * Created By: Namratha
 * Date: 30-03-2026
 */
@Component
public class NotificationListener {

    private static final Logger log = LoggerFactory.getLogger(NotificationListener.class);

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromEmail;

    /* Method: NotificationListener (constructor)
     * Description: Injects the JavaMailSender configured with Gmail SMTP.
     * @param mailSender - the mail sender bean auto-configured by Spring Boot
     */
    public NotificationListener(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    /* Method: handleNotification
     * Description: Consumes a notification event from RabbitMQ and sends
     *              an email to the customer. Logs success or failure.
     *              Called automatically when a message arrives on notification.queue.
     * @param request - the deserialized notification event from RabbitMQ
     */
    @RabbitListener(queues = RabbitMQConfig.NOTIFICATION_QUEUE)
    public void handleNotification(NotificationRequest request) {
        log.info("[NOTIFICATION] Received: type={} to={} subject={}",
                request.getType(), request.getRecipientEmail(), request.getSubject());

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(request.getRecipientEmail());
            message.setSubject(request.getSubject());
            message.setText(request.getMessage());

            mailSender.send(message);
            log.info("[EMAIL] Sent successfully to: {}", request.getRecipientEmail());

        } catch (Exception e) {
            // Email failure is non-critical — log and continue
            log.error("[EMAIL] Failed to send to {}: {}", request.getRecipientEmail(), e.getMessage());
        }
    }
}
