package com.oj.worker.messaging;

import com.oj.worker.model.JudgeResultMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Publishes verdicts back to the backend via the result queue.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ResultPublisher {

    private final RabbitTemplate rabbitTemplate;

    @Value("${oj.rabbitmq.submission-exchange}")
    private String exchange;
    @Value("${oj.rabbitmq.result-routing-key}")
    private String resultRoutingKey;

    public void publish(JudgeResultMessage result) {
        rabbitTemplate.convertAndSend(exchange, resultRoutingKey, result);
        log.info("Published verdict {} for submission {}", result.verdict(), result.submissionId());
    }
}
