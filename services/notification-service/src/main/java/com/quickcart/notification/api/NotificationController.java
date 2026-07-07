package com.quickcart.notification.api;

import com.quickcart.notification.common.ApiResponse;
import com.quickcart.notification.dto.NotificationDtos.NotificationResponse;
import com.quickcart.notification.service.NotificationService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {
  private final NotificationService notificationService;

  @GetMapping
  public ApiResponse<List<NotificationResponse>> notifications() {
    return ApiResponse.ok(notificationService.recent().stream().map(NotificationResponse::from).toList());
  }
}
