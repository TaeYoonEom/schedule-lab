package com.etyproject.notificationservice.notification.scheduler;

import com.etyproject.notificationservice.notification.domain.InterviewReminder;
import com.etyproject.notificationservice.notification.repository.InterviewReminderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class InterviewReminderScheduler {

    private final InterviewReminderRepository interviewReminderRepository;

    @Scheduled(fixedDelay = 10_000)
    public void pollDueReminders(){
        List<InterviewReminder> dueReminders =
                interviewReminderRepository.findByReminderAtLessThanEqualAndPublishedAtIsNullOrderByReminderAtAsc(
                Instant.now()
        );
        log.info("발행할 면접 리마인더 {} 건", dueReminders.size());
    }
}
