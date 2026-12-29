package com.etyproject.schedulelab.routine.scheduler;

import com.etyproject.schedulelab.routine.service.DailyRoutineCommandService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class DailyRoutineScheduler {

    private final DailyRoutineCommandService dailyRoutineCommandService;

    @EventListener(ApplicationReadyEvent.class)
    @Scheduled(cron = "${app.routine.disable-expired-cron}", zone = "Asia/Seoul")
    public void disableExpiredRoutines() {
        try {
            int disabledCount = dailyRoutineCommandService.disableExpiredRoutines();
            log.info("만료된 데일리 루틴 {}건을 비활성화했습니다.", disabledCount);
        } catch (Exception e) {
            log.error("만료된 데일리 루틴 비활성화 중 오류가 발생했습니다.", e);
        }
    }
}
