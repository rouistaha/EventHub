package com.eventhub.reservation_service.messaging;

import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.amqp.core.FanoutExchange;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;

@Configuration
public class RabbitMQConfig {

    public static final String RESERVATION_QUEUE = "reservation.created";

    public static final String EVENT_EXCHANGE = "eventhub.events";
    public static final String EVENT_CANCELLED_QUEUE = "reservation.event.cancelled";

    public static final String NOTIFICATION_CANCELLED_QUEUE ="reservation.cancelled";

    @Bean
    public Queue reservationQueue() {
        return new Queue(RESERVATION_QUEUE, true);
    }


    @Bean
    public FanoutExchange eventExchange() {
        return new FanoutExchange(EVENT_EXCHANGE, true, false);
    }

    @Bean
    public Queue eventCancelledQueue() {
        return new Queue(EVENT_CANCELLED_QUEUE, true);
    }

    @Bean
    public Binding eventCancelledBinding() {
        return BindingBuilder
                .bind(eventCancelledQueue())
                .to(eventExchange());
    }

    @Bean
    public Queue notificationCancelledQueue() {
        return new Queue(NOTIFICATION_CANCELLED_QUEUE, true);
    }
}