package com.oj.judge.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Map;

/**
 * Declares the submission judging topology:
 *  - a durable direct exchange + queue for judge jobs (with a dead-letter route)
 *  - a result queue the worker publishes verdicts to
 *  - a dead-letter exchange + queue for poison / repeatedly-failing messages
 */
@Configuration
@EnableConfigurationProperties(RabbitProperties.class)
public class RabbitMQConfig {

    private final RabbitProperties props;

    public RabbitMQConfig(RabbitProperties props) {
        this.props = props;
    }

    @Bean
    public DirectExchange submissionExchange() {
        return ExchangeBuilder.directExchange(props.submissionExchange()).durable(true).build();
    }

    @Bean
    public DirectExchange deadLetterExchange() {
        return ExchangeBuilder.directExchange(props.dlxExchange()).durable(true).build();
    }

    @Bean
    public Queue submissionQueue() {
        return QueueBuilder.durable(props.submissionQueue())
                .withArgument("x-dead-letter-exchange", props.dlxExchange())
                .withArgument("x-dead-letter-routing-key", props.dlq())
                .build();
    }

    @Bean
    public Queue resultQueue() {
        return QueueBuilder.durable(props.resultQueue()).build();
    }

    @Bean
    public Queue deadLetterQueue() {
        return QueueBuilder.durable(props.dlq()).build();
    }

    @Bean
    public Binding submissionBinding() {
        return BindingBuilder.bind(submissionQueue())
                .to(submissionExchange())
                .with(props.submissionRoutingKey());
    }

    @Bean
    public Binding resultBinding() {
        return BindingBuilder.bind(resultQueue())
                .to(submissionExchange())
                .with(props.resultRoutingKey());
    }

    @Bean
    public Binding dlqBinding() {
        return BindingBuilder.bind(deadLetterQueue())
                .to(deadLetterExchange())
                .with(props.dlq());
    }

    @Bean
    public MessageConverter jsonMessageConverter(com.fasterxml.jackson.databind.ObjectMapper mapper) {
        return new Jackson2JsonMessageConverter(mapper);
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory, MessageConverter converter) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(converter);
        return template;
    }
}
