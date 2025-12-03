package com.safetyequipment.backend.dto;

import com.safetyequipment.backend.entity.Order;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderDTO {

    private Long id;
    private Long userId;
    private String userName;
    private List<OrderItemDTO> products;
    private BigDecimal total;
    private BigDecimal shippingCost;
    private String status;
    private String shippingAddress;
    private String firstName;
    private String lastName;
    private String email;
    private String city;
    private String zipCode;
    private LocalDateTime createdAt;

    public static OrderDTO fromEntity(Order order) {
        return OrderDTO.builder()
                .id(order.getId())
                .userId(order.getUser().getId())
                .userName(order.getUser().getName())
                .products(order.getOrderItems().stream()
                        .map(OrderItemDTO::fromEntity)
                        .collect(Collectors.toList()))
                .total(order.getTotal())
                .shippingCost(order.getShippingCost())
                .status(order.getStatus().name())
                .shippingAddress(order.getShippingAddress())
                .firstName(order.getFirstName())
                .lastName(order.getLastName())
                .email(order.getEmail())
                .city(order.getCity())
                .zipCode(order.getZipCode())
                .createdAt(order.getCreatedAt())
                .build();
    }
}

