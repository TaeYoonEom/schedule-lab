package com.etyproject.schedulelab.routine.repository;

import com.etyproject.schedulelab.routine.domain.DailyRoutine;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface DailyRoutineCommandRepository extends JpaRepository<DailyRoutine, UUID> {

}
