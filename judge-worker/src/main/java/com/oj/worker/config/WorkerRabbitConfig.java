package com.oj.worker.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Declares (idempotently) the same topology the backend owns and wires a
 * concurrent, manually-acknowledged listener container for judging jobs.
 */
@Configuration
public class WorkerRabbitConfig {

    @Value("${oj.rabbitmq.submission-exchange}")
    private String submissionExchange;
    @Value("${oj.rabbitmq.submission-queue}")
    private String submissionQueue;
    @Value("${oj.rabbitmq.submission-routing-key}")
    private String submissionRoutingKey;
    @Value("${oj.rabbitmq.result-queue}")
    private String resultQueue;
    @Value("${oj.rabbitmq.dlx-exchange}")
    private String dlxExchange;
    @Value("${oj.rabbitmq.dlq}")
    private String dlq;
    @Value("${oj.judge.concurrency:2}")
    private int concurrency;

    @Bean
    public DirectExchange submissionExchange() {
        return ExchangeBuilder.directExchange(submissionExchange).durable(true).build();
    }

    @Bean
    public DirectExchange deadLetterExchange() {
        return ExchangeBuilder.directExchange(dlxExchange).durable(true).build();
    }

    @Bean
    public Queue submissionQueue() {
        return QueueBuilder.durable(submissionQueue)
                .withArgument("x-dead-letter-exchange", dlxExchange)
                .withArgument("x-dead-letter-routing-key", dlq)
                .build();
    }

    @Bean
    public Queue resultQueue() {
        return QueueBuilder.durable(resultQueue).build();
    }

    @Bean
    public Queue deadLetterQueue() {
        return QueueBuilder.durable(dlq).build();
    }

    @Bean
    public Binding submissionBinding() {
        return BindingBuilder.bind(submissionQueue()).to(submissionExchange()).with(submissionRoutingKey);
    }

    @Bean
    public Binding dlqBinding() {
        return BindingBuilder.bind(deadLetterQueue()).to(deadLetterExchange()).with(dlq);
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory cf, MessageConverter converter) {
        RabbitTemplate template = new RabbitTemplate(cf);
        template.setMessageConverter(converter);
        return template;
    }

    @Bean
    public SimpleRabbitListenerContainerFactory rabbitListenerContainerFactory(
            ConnectionFactory cf, MessageConverter converter) {
        SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
        factory.setConnectionFactory(cf);
        factory.setMessageConverter(converter);
        factory.setAcknowledgeMode(org.springframework.amqp.core.AcknowledgeMode.MANUAL);
        factory.setConcurrentConsumers(concurrency);
        factory.setMaxConcurrentConsumers(Math.max(concurrency, concurrency * 2));
        factory.setPrefetchCount(1);
        return factory;
    }
}
