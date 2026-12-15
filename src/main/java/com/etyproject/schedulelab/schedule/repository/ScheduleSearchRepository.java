package com.etyproject.schedulelab.schedule.repository;

import com.etyproject.schedulelab.schedule.domain.QSchedule;
import com.etyproject.schedulelab.schedule.domain.Schedule;
import com.etyproject.schedulelab.schedule.domain.enums.ScheduleType;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.OrderSpecifier;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
@RequiredArgsConstructor
public class ScheduleSearchRepository {
    private final JPAQueryFactory queryFactory;

    QSchedule schedule = QSchedule.schedule;
    public Page<Schedule> search(
            ScheduleType type,
            LocalDate from,
            LocalDate to,
            String companyName,
            Pageable pageable
    ) {
        BooleanBuilder conditions = new BooleanBuilder(schedule.deletedAt.isNull());
        if(type != null){
            conditions.and(schedule.type.eq(type));
        }

        if(from != null){
            conditions.and(schedule.startDate.goe(from));
        }

        if(to != null){
            conditions.and(schedule.startDate.loe(to));
        }

        if(companyName != null && !companyName.isBlank()){
            conditions.and(schedule.companyName.containsIgnoreCase(companyName.strip()));
        }

        Sort.Order requestedSort = pageable.getSort().getOrderFor("startDate");

        OrderSpecifier<LocalDate> dateOrder =
                requestedSort != null && requestedSort.isDescending()
                ? schedule.startDate.desc() : schedule.startDate.asc();

        List<Schedule> content = queryFactory.selectFrom(schedule)
                .where(conditions)
                .orderBy(dateOrder, schedule.id.asc())
                .offset(pageable.getOffset())
                .limit(pageable.getPageSize())
                .fetch();

        Long total = queryFactory.select(schedule.count())
                .from(schedule)
                .where(conditions)
                .fetchOne();

        return new PageImpl<>(content, pageable, total == null ? 0L : total);
    }
}
