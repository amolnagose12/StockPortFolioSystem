package com.stockportfolio.dto.response;

import com.stockportfolio.entity.AlertChannel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationResponseDTO {

    private Long id;
    private Long alertRuleId;
    private String title;
    private String message;
    private AlertChannel channel;
    private boolean isRead;
    private LocalDateTime createdAt;
}
