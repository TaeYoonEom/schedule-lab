package com.etyproject.schedulelab.routine.service;

import com.etyproject.schedulelab.routine.domain.DailyRoutine;
import com.etyproject.schedulelab.routine.dto.command.CreateDailyRoutineRequest;
import com.etyproject.schedulelab.routine.repository.DailyRoutineCommandRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DailyRoutineCommandService {
    private final DailyRoutineCommandRepository dailyRoutineCommandRepository;

    @Transactional
    public UUID create(CreateDailyRoutineRequest request) {
        DailyRoutine dailyRoutine = new DailyRoutine(
                request.title(),
                request.startDate(),
                request.endDate()
        );

        DailyRoutine saved = dailyRoutineCommandRepository.save(dailyRoutine);

        return saved.getId();
    }
}
