package com.oj.judge.submission.messaging;

import com.oj.judge.submission.entity.Verdict;
import com.oj.judge.submission.service.SubmissionService;
import com.rabbitmq.client.Channel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * Consumes verdicts published by the judge worker and persists them.
 * Uses manual acknowledgement so a processing failure re-queues the message.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ResultConsumer {

    private final SubmissionService submissionService;

    @RabbitListener(queues = "${oj.rabbitmq.result-queue}")
    public void onResult(@Payload JudgeResultMessage result,
                         Channel channel,
                         @Header(org.springframework.amqp.support.AmqpHeaders.DELIVERY_TAG) long deliveryTag)
            throws IOException {
        try {
            Verdict verdict = Verdict.valueOf(result.verdict());
            submissionService.applyResult(
                    result.submissionId(), verdict, result.score(), result.timeUsedMs(),
                    result.memoryUsedKb(), result.passedTests(), result.totalTests(),
                    result.failedTestIndex(), result.compileOutput(), result.errorMessage());
            channel.basicAck(deliveryTag, false);
        } catch (Exception ex) {
            log.error("Failed to process judge result for submission {}: {}",
                    result.submissionId(), ex.getMessage(), ex);
            // Do not requeue endlessly; send to DLQ after redelivery.
            channel.basicNack(deliveryTag, false, false);
        }
    }
}
