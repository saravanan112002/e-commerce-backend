package com.safetyequipment.backend.controller;

import com.safetyequipment.backend.dto.OrderDTO;
import com.safetyequipment.backend.dto.OrderRequest;
import com.safetyequipment.backend.dto.PageResponse;
import com.safetyequipment.backend.entity.User;
import com.safetyequipment.backend.security.CustomUserDetailsService;
import com.safetyequipment.backend.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
@Tag(name = "Orders", description = "Order management endpoints")
@SecurityRequirement(name = "bearerAuth")
public class OrderController {

    private final OrderService orderService;
    private final CustomUserDetailsService userDetailsService;

    @GetMapping
    @Operation(summary = "Get current user's orders")
    public ResponseEntity<PageResponse<OrderDTO>> getMyOrders(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        User user = userDetailsService.getUserByEmail(userDetails.getUsername());
        return ResponseEntity.ok(orderService.getOrdersByUserId(user.getId(), page, size));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get order by ID")
    public ResponseEntity<OrderDTO> getOrderById(@PathVariable Long id) {
        return ResponseEntity.ok(orderService.getOrderById(id));
    }

    @PostMapping
    @Operation(summary = "Create new order")
    public ResponseEntity<OrderDTO> createOrder(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody OrderRequest request) {
        User user = userDetailsService.getUserByEmail(userDetails.getUsername());
        OrderDTO order = orderService.createOrder(user.getId(), request);
        return new ResponseEntity<>(order, HttpStatus.CREATED);
    }
}

