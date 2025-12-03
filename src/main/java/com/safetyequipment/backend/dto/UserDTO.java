package com.safetyequipment.backend.dto;

import com.safetyequipment.backend.entity.User;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserDTO {

    private Long id;
    private String name;
    private String email;
    private String phone;
    private Boolean isBlocked;
    private Integer totalOrders;
    private BigDecimal totalSpent;
    private String role;
    private LocalDateTime createdAt;

    public static UserDTO fromEntity(User user) {
        return UserDTO.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .phone(user.getPhone())
                .isBlocked(user.getIsBlocked())
                .totalOrders(user.getTotalOrders())
                .totalSpent(user.getTotalSpent())
                .role(user.getRole().name())
                .createdAt(user.getCreatedAt())
                .build();
    }
}

