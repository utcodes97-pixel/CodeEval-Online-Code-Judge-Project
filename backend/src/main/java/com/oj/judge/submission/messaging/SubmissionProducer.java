package com.oj.judge.submission.messaging;

import com.oj.judge.config.RabbitProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

/**
 * Publishes judging jobs onto the submission exchange.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class SubmissionProducer {

    private final RabbitTemplate rabbitTemplate;
    private final RabbitProperties props;

    public void publish(SubmissionJobMessage job) {
        rabbitTemplate.convertAndSend(
                props.submissionExchange(), props.submissionRoutingKey(), job);
        log.info("Published judge job for submission {}", job.submissionId());
    }
}
