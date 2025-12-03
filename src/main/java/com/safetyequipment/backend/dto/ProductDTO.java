package com.safetyequipment.backend.dto;

import com.safetyequipment.backend.entity.Product;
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
public class ProductDTO {

    private Long id;
    private String name;
    private String description;
    private BigDecimal price;
    private String category;
    private Integer stock;
    private String image;
    private BigDecimal rating;
    private Integer reviews;
    private Boolean inStock;
    private Boolean featured;
    private LocalDateTime createdAt;

    public static ProductDTO fromEntity(Product product) {
        return ProductDTO.builder()
                .id(product.getId())
                .name(product.getName())
                .description(product.getDescription())
                .price(product.getPrice())
                .category(product.getCategory() != null ? product.getCategory().getName() : null)
                .stock(product.getStock())
                .image(product.getImage())
                .rating(product.getRating())
                .reviews(product.getReviews())
                .inStock(product.getInStock())
                .featured(product.getFeatured())
                .createdAt(product.getCreatedAt())
                .build();
    }
}

