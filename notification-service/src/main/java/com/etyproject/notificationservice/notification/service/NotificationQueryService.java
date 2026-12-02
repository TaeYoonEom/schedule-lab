package com.etyproject.notificationservice.notification.service;

import com.etyproject.notificationservice.notification.domain.Notification;
import com.etyproject.notificationservice.notification.dto.query.NotificationQueryResponse;
import com.etyproject.notificationservice.notification.repository.NotificationQueryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class NotificationQueryService {
    private final NotificationQueryRepository notificationQueryRepository;

    @Transactional(readOnly = true)
    public Page<NotificationQueryResponse> findAll(Pageable pageable) {
        Page<Notification> notification =
                notificationQueryRepository.findAllByOrderByCreatedAtDesc(
                        pageable
                );
        return notification.map(NotificationQueryResponse::from);
    }
}
