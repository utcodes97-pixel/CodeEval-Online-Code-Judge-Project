package com.oj.judge.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Names of the RabbitMQ topology bound from the "oj.rabbitmq" prefix.
 */
@ConfigurationProperties(prefix = "oj.rabbitmq")
public record RabbitProperties(
        String submissionExchange,
        String submissionQueue,
        String submissionRoutingKey,
        String resultQueue,
        String resultRoutingKey,
        String dlxExchange,
        String dlq) {
}
