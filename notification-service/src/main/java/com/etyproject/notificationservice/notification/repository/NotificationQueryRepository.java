package com.etyproject.notificationservice.notification.repository;

import com.etyproject.notificationservice.notification.domain.Notification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.UUID;

public interface NotificationQueryRepository extends JpaRepository<Notification, UUID> {

    @Query(value = """
        select n
        from Notification n
        where n.deletedAt is null 
            and not exists (
                    select d.scheduleId
                    from DeletedSchedule d
                    where d.scheduleId = n.scheduleId
                    )
        order by n.createdAt desc 
        """, countQuery = """
        select count(n)
        from Notification n
        where n.deletedAt is null
          and not exists (
              select d.scheduleId
              from DeletedSchedule d
              where d.scheduleId = n.scheduleId
          )
    """)
    Page<Notification> findActiveNotification(Pageable pageable);
}