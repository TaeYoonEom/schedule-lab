package com.etyproject.notificationservice.notification.scheduler;

import com.etyproject.notificationservice.notification.domain.InterviewReminder;
import com.etyproject.notificationservice.notification.publisher.InterviewReminderPublisher;
import com.etyproject.notificationservice.notification.repository.InterviewReminderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.AmqpException;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeoutException;

@Slf4j
@Component
@RequiredArgsConstructor
public class InterviewReminderScheduler {

    private final InterviewReminderRepository interviewReminderRepository;
    private final InterviewReminderPublisher interviewReminderPublisher;

    @Scheduled(fixedDelay = 10_000)
    public void pollDueReminders(){
        List<InterviewReminder> dueReminders =
                interviewReminderRepository.findByReminderAtLessThanEqualAndPublishedAtIsNullOrderByReminderAtAsc(
                Instant.now()
        );
        log.info("발행할 면접 리마인더 {} 건", dueReminders.size());

        for(InterviewReminder interviewReminder : dueReminders) {
            UUID scheduleId = interviewReminder.getScheduleId();

            try {
                boolean published = interviewReminderPublisher.publish(scheduleId);

                if(published) {
                    interviewReminderRepository.markPublished(scheduleId, Instant.now());
                }
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
                return;
            } catch (ExecutionException | TimeoutException | AmqpException exception) {
                log.warn("면접 리마인더 발행 실패. scheduleId={}", scheduleId, exception);
            }
        }
    }
}
