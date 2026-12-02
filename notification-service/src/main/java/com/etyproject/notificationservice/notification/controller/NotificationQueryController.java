package com.etyproject.notificationservice.notification.controller;

import com.etyproject.notificationservice.notification.dto.query.NotificationPageResponse;
import com.etyproject.notificationservice.notification.dto.query.NotificationQueryResponse;
import com.etyproject.notificationservice.notification.service.NotificationQueryService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/notifications")
public class NotificationQueryController {
    private final NotificationQueryService notificationQueryService;

    @GetMapping
    public ResponseEntity<NotificationPageResponse> findAll(Pageable pageable) {
        Page<NotificationQueryResponse> result =
                notificationQueryService.findAll(pageable);

        return ResponseEntity.ok(NotificationPageResponse.from(result));
    }
}
