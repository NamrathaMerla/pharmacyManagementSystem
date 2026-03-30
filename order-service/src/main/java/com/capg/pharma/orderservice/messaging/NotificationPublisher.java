package com.capg.pharma.orderservice.messaging;

import com.capg.pharma.orderservice.dto.NotificationRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

/*
 * NotificationPublisher Class
 *
 * RabbitMQ publisher for order-related notification events.
 * Publishes NotificationRequest messages to the pharmacy exchange.
 * Failures are caught and logged as warnings — notification delivery is
 * non-critical and must not block order placement.
 *
 * Created By: Namratha
 * Date: 30-03-2026
 */
@Component
public class NotificationPublisher {

    private static final Logger log = LoggerFactory.getLogger(NotificationPublisher.class);

    private final RabbitTemplate rabbitTemplate;

    /* Method: NotificationPublisher (constructor)
     * Description: Injects the configured RabbitTemplate.
     * @param rabbitTemplate - the template for sending messages to RabbitMQ
     */
    public NotificationPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    /* Method: publish
     * Description: Publishes a notification event to the pharmacy exchange.
     *              Sends to pharmacy.exchange with routing key notification.send.
     *              If RabbitMQ is unavailable, the exception is caught and logged
     *              so the order placement is not affected.
     * @param request - the notification payload to publish
     */
    public void publish(NotificationRequest request) {
        try {
            rabbitTemplate.convertAndSend(RabbitMQConfig.EXCHANGE, RabbitMQConfig.ROUTING_KEY, request);
            log.info("[MQ] Notification published: type={} to={}", request.getType(), request.getRecipientEmail());
        } catch (Exception e) {
            log.warn("[MQ] Failed to publish notification: {}", e.getMessage());
        }
    }
}
