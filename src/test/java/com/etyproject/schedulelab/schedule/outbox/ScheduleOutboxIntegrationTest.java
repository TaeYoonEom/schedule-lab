package com.etyproject.schedulelab.schedule.outbox;

import com.etyproject.schedulelab.schedule.domain.enums.ScheduleType;
import com.etyproject.schedulelab.schedule.dto.command.CreateScheduleRequest;
import com.etyproject.schedulelab.schedule.service.ScheduleCommandService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.LocalDate;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class ScheduleOutboxIntegrationTest {

    @Autowired
    private ScheduleCommandService scheduleCommandService;

    @Autowired
    private ScheduleOutboxRepository scheduleOutboxRepository;

    @Autowired
    private PlatformTransactionManager transactionManager;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @MockitoBean
    private ScheduleOutBoxPublisher publisher;

    @Test
    @DisplayName("일정 등록을 롤백하면 일정과 아웃박스가 함께 사라진다.")
    void rollsBackScheduleAndOutboxOnCreate() {
        //Given
        CreateScheduleRequest request = new CreateScheduleRequest(
                ScheduleType.INTERVIEW,
                "Outbox 롤백 테스트",
                LocalDate.now().plusDays(1),
                null,
                null,
                "테스트 회사",
                null,
                null
        );

        String countSchedules = "select count(*) from schedules where id = ?";
        String countOutbox = "select count(*) from schedule_outbox_events where schedule_id = ?";

        // When
        TransactionTemplate transaction = new TransactionTemplate(transactionManager);
        UUID scheduleId = transaction.execute(status -> {
            UUID id = scheduleCommandService.create(request);
            scheduleOutboxRepository.flush();

            assertThat(jdbcTemplate.queryForObject(countSchedules, Long.class, id))
                    .isEqualTo(1L);
            assertThat(jdbcTemplate.queryForObject(countOutbox, Long.class, id))
                    .isEqualTo(1L);

            status.setRollbackOnly();
            return id;
        });

        // Then
        assertThat(jdbcTemplate.queryForObject(countSchedules, Long.class, scheduleId))
                .isZero();
        assertThat(jdbcTemplate.queryForObject(countOutbox, Long.class, scheduleId))
                .isZero();
    }
}
