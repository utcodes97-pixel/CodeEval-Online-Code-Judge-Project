package com.oj.worker.messaging;

import com.oj.worker.model.JudgeResultMessage;
import com.oj.worker.model.SubmissionJobMessage;
import com.oj.worker.model.Verdict;
import com.oj.worker.service.JudgeService;
import com.rabbitmq.client.Channel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * Consumes judging jobs, runs them through the pipeline and publishes the
 * verdict. Implements a bounded retry: a redelivered message that fails again
 * is dead-lettered (nack, requeue=false) instead of looping forever.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class JobConsumer {

    private final JudgeService judgeService;
    private final ResultPublisher resultPublisher;

    @RabbitListener(queues = "${oj.rabbitmq.submission-queue}",
            containerFactory = "rabbitListenerContainerFactory")
    public void onJob(@Payload SubmissionJobMessage job,
                      Channel channel,
                      @Header(AmqpHeaders.DELIVERY_TAG) long deliveryTag,
                      @Header(name = AmqpHeaders.REDELIVERED, required = false) Boolean redelivered)
            throws IOException {
        log.info("Received judge job for submission {}", job.submissionId());
        try {
            JudgeResultMessage result = judgeService.judge(job);
            resultPublisher.publish(result);
            channel.basicAck(deliveryTag, false);
        } catch (Exception ex) {
            log.error("Judging failed for submission {} (redelivered={}): {}",
                    job.submissionId(), redelivered, ex.getMessage(), ex);
            if (Boolean.TRUE.equals(redelivered)) {
                // Second failure: publish an INTERNAL_ERROR verdict and dead-letter the job.
                safePublishInternalError(job);
                channel.basicNack(deliveryTag, false, false);
            } else {
                // First failure: requeue once for a transient-error retry.
                channel.basicNack(deliveryTag, false, true);
            }
        }
    }

    private void safePublishInternalError(SubmissionJobMessage job) {
        try {
            int total = job.testCases() == null ? 0 : job.testCases().size();
            resultPublisher.publish(new JudgeResultMessage(job.submissionId(),
                    Verdict.INTERNAL_ERROR.name(), 0, null, null, 0, total, null, null,
                    "Judging failed after retry"));
        } catch (Exception e) {
            log.error("Failed to publish internal-error verdict for {}", job.submissionId(), e);
        }
    }
}
