package com.safetyequipment.backend.service;

import com.safetyequipment.backend.dto.OrderDTO;
import com.safetyequipment.backend.dto.OrderRequest;
import com.safetyequipment.backend.dto.PageResponse;
import com.safetyequipment.backend.entity.*;
import com.safetyequipment.backend.exception.ResourceNotFoundException;
import com.safetyequipment.backend.repository.OrderRepository;
import com.safetyequipment.backend.repository.ProductRepository;
import com.safetyequipment.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final CartService cartService;

    public PageResponse<OrderDTO> getAllOrders(int page, int size) {
        Pageable pageable = PageRequest.of(page - 1, size, Sort.by("createdAt").descending());
        Page<OrderDTO> orderPage = orderRepository.findAll(pageable).map(OrderDTO::fromEntity);
        return PageResponse.from(orderPage);
    }

    public OrderDTO getOrderById(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + id));
        return OrderDTO.fromEntity(order);
    }

    public PageResponse<OrderDTO> getOrdersByUserId(Long userId, int page, int size) {
        Pageable pageable = PageRequest.of(page - 1, size, Sort.by("createdAt").descending());
        Page<OrderDTO> orderPage = orderRepository.findByUserId(userId, pageable).map(OrderDTO::fromEntity);
        return PageResponse.from(orderPage);
    }

    public PageResponse<OrderDTO> getOrdersByStatus(Order.OrderStatus status, int page, int size) {
        Pageable pageable = PageRequest.of(page - 1, size, Sort.by("createdAt").descending());
        Page<OrderDTO> orderPage = orderRepository.findByStatus(status, pageable).map(OrderDTO::fromEntity);
        return PageResponse.from(orderPage);
    }

    public List<OrderDTO> getRecentOrders(int limit) {
        Pageable pageable = PageRequest.of(0, limit);
        return orderRepository.findRecentOrders(pageable).stream()
                .map(OrderDTO::fromEntity)
                .collect(Collectors.toList());
    }

    @Transactional
    public OrderDTO createOrder(Long userId, OrderRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Order order = Order.builder()
                .user(user)
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .email(request.getEmail())
                .shippingAddress(request.getAddress())
                .city(request.getCity())
                .zipCode(request.getZipCode())
                .status(Order.OrderStatus.PENDING)
                .build();

        BigDecimal total = BigDecimal.ZERO;

        for (OrderRequest.CartItemRequest itemRequest : request.getItems()) {
            Product product = productRepository.findById(itemRequest.getProductId())
                    .orElseThrow(() -> new ResourceNotFoundException("Product not found"));

            OrderItem orderItem = OrderItem.builder()
                    .product(product)
                    .productName(product.getName())
                    .quantity(itemRequest.getQuantity())
                    .price(product.getPrice())
                    .build();

            order.addOrderItem(orderItem);
            total = total.add(product.getPrice().multiply(BigDecimal.valueOf(itemRequest.getQuantity())));

            // Update product stock
            product.setStock(product.getStock() - itemRequest.getQuantity());
            if (product.getStock() <= 0) {
                product.setInStock(false);
            }
            productRepository.save(product);
        }

        // Calculate shipping
        BigDecimal shippingCost = total.compareTo(BigDecimal.valueOf(100)) > 0 
                ? BigDecimal.ZERO : BigDecimal.valueOf(10);
        order.setShippingCost(shippingCost);
        order.setTotal(total.add(shippingCost));

        Order savedOrder = orderRepository.save(order);

        // Update user stats
        user.setTotalOrders(user.getTotalOrders() + 1);
        user.setTotalSpent(user.getTotalSpent().add(order.getTotal()));
        userRepository.save(user);

        // Clear the user's cart
        cartService.clearCart(userId);

        return OrderDTO.fromEntity(savedOrder);
    }

    @Transactional
    public OrderDTO updateOrderStatus(Long id, Order.OrderStatus status) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));
        order.setStatus(status);
        Order savedOrder = orderRepository.save(order);
        return OrderDTO.fromEntity(savedOrder);
    }

    public long countOrders() {
        return orderRepository.countOrders();
    }

    public BigDecimal getTotalSales() {
        return orderRepository.getTotalSales();
    }
}

