package com.capg.pharma.notificationservice.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/*
 * RabbitMQConfig Class
 *
 * RabbitMQ configuration for the Notification Service (consumer side).
 * Declares the exchange, queue, and binding that the notification listener
 * uses to receive ORDER_PLACED and other notification events from order-service.
 * Exchange: pharmacy.exchange (TopicExchange)
 * Queue: notification.queue (durable)
 * Routing key: notification.send
 *
 * Created By: Namratha
 * Date: 30-03-2026
 */
@Configuration
public class RabbitMQConfig {

    public static final String EXCHANGE = "pharmacy.exchange";
    public static final String NOTIFICATION_QUEUE = "notification.queue";
    public static final String ROUTING_KEY = "notification.send";

    /* Method: exchange
     * Description: Declares the durable topic exchange on the broker.
     *              Both order-service and notification-service declare this
     *              exchange — RabbitMQ handles duplicate declarations safely.
     * @return a durable TopicExchange
     */
    @Bean
    public TopicExchange exchange() {
        return new TopicExchange(EXCHANGE);
    }

    /* Method: notificationQueue
     * Description: Declares the notification queue as durable so it survives
     *              broker restarts without losing messages.
     * @return a durable Queue
     */
    @Bean
    public Queue notificationQueue() {
        return QueueBuilder.durable(NOTIFICATION_QUEUE).build();
    }

    /* Method: binding
     * Description: Binds the notification queue to the exchange with the routing key.
     *              Messages published with routing key notification.send will be
     *              delivered to this queue.
     * @param notificationQueue - the queue to bind
     * @param exchange          - the exchange to bind to
     * @return the configured Binding
     */
    @Bean
    public Binding binding(Queue notificationQueue, TopicExchange exchange) {
        return BindingBuilder.bind(notificationQueue).to(exchange).with(ROUTING_KEY);
    }

    /* Method: messageConverter
     * Description: Configures JSON message deserialization for incoming RabbitMQ messages.
     *              Uses Jackson to convert JSON bytes to Java objects automatically.
     * @return a Jackson2JsonMessageConverter bean
     */
    @Bean
    public Jackson2JsonMessageConverter messageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    /* Method: rabbitTemplate
     * Description: Configures the RabbitTemplate with JSON message conversion.
     * @param connectionFactory - the RabbitMQ connection factory
     * @return a configured RabbitTemplate
     */
    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(messageConverter());
        return template;
    }
}
