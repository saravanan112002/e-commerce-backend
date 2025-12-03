package com.safetyequipment.backend.service;

import com.safetyequipment.backend.dto.PageResponse;
import com.safetyequipment.backend.dto.ProductDTO;
import com.safetyequipment.backend.dto.ProductRequest;
import com.safetyequipment.backend.entity.Category;
import com.safetyequipment.backend.entity.Product;
import com.safetyequipment.backend.exception.ResourceNotFoundException;
import com.safetyequipment.backend.repository.ProductRepository;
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
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryService categoryService;

    public PageResponse<ProductDTO> getAllProducts(int page, int size) {
        Pageable pageable = PageRequest.of(page - 1, size, Sort.by("createdAt").descending());
        Page<ProductDTO> productPage = productRepository.findAll(pageable).map(ProductDTO::fromEntity);
        return PageResponse.from(productPage);
    }

    public ProductDTO getProductById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));
        return ProductDTO.fromEntity(product);
    }

    public List<ProductDTO> getFeaturedProducts() {
        return productRepository.findByFeaturedTrue().stream()
                .map(ProductDTO::fromEntity)
                .collect(Collectors.toList());
    }

    public PageResponse<ProductDTO> getProductsByCategory(String category, int page, int size) {
        Pageable pageable = PageRequest.of(page - 1, size, Sort.by("createdAt").descending());
        Page<ProductDTO> productPage = productRepository.findByCategoryName(category, pageable)
                .map(ProductDTO::fromEntity);
        return PageResponse.from(productPage);
    }

    public PageResponse<ProductDTO> getProductsByCategoryId(Long categoryId, int page, int size) {
        Pageable pageable = PageRequest.of(page - 1, size, Sort.by("createdAt").descending());
        Page<ProductDTO> productPage = productRepository.findByCategoryId(categoryId, pageable)
                .map(ProductDTO::fromEntity);
        return PageResponse.from(productPage);
    }

    public PageResponse<ProductDTO> searchProducts(String query, int page, int size) {
        Pageable pageable = PageRequest.of(page - 1, size, Sort.by("createdAt").descending());
        Page<ProductDTO> productPage = productRepository.searchProducts(query, pageable)
                .map(ProductDTO::fromEntity);
        return PageResponse.from(productPage);
    }

    public PageResponse<ProductDTO> getProductsWithFilters(String categoryName, BigDecimal minPrice,
                                                            BigDecimal maxPrice, Boolean inStock,
                                                            int page, int size) {
        Pageable pageable = PageRequest.of(page - 1, size, Sort.by("createdAt").descending());
        Page<ProductDTO> productPage = productRepository
                .findWithFilters(categoryName, minPrice, maxPrice, inStock, pageable)
                .map(ProductDTO::fromEntity);
        return PageResponse.from(productPage);
    }

    @Transactional
    public ProductDTO createProduct(ProductRequest request) {
        Category category = null;

        // First try to get category by ID (preferred)
        if (request.getCategoryId() != null) {
            category = categoryService.getCategoryEntityById(request.getCategoryId());
        }
        // Fallback to category name if ID is not provided
        else if (request.getCategory() != null) {
            category = categoryService.getOrCreateCategory(request.getCategory());
        }

        Product product = Product.builder()
                .name(request.getName())
                .description(request.getDescription())
                .price(request.getPrice())
                .category(category)
                .stock(request.getStock() != null ? request.getStock() : 0)
                .image(request.getImage())
                .rating(request.getRating() != null ? request.getRating() : BigDecimal.ZERO)
                .reviews(request.getReviews() != null ? request.getReviews() : 0)
                .inStock(request.getInStock() != null ? request.getInStock() : true)
                .featured(request.getFeatured() != null ? request.getFeatured() : false)
                .build();

        Product savedProduct = productRepository.save(product);
        return ProductDTO.fromEntity(savedProduct);
    }

    @Transactional
    public ProductDTO updateProduct(Long id, ProductRequest request) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));

        if (request.getName() != null) product.setName(request.getName());
        if (request.getDescription() != null) product.setDescription(request.getDescription());
        if (request.getPrice() != null) product.setPrice(request.getPrice());

        // First try to get category by ID (preferred)
        if (request.getCategoryId() != null) {
            Category category = categoryService.getCategoryEntityById(request.getCategoryId());
            product.setCategory(category);
        }
        // Fallback to category name if ID is not provided
        else if (request.getCategory() != null) {
            Category category = categoryService.getOrCreateCategory(request.getCategory());
            product.setCategory(category);
        }

        if (request.getStock() != null) product.setStock(request.getStock());
        if (request.getImage() != null) product.setImage(request.getImage());
        if (request.getRating() != null) product.setRating(request.getRating());
        if (request.getReviews() != null) product.setReviews(request.getReviews());
        if (request.getInStock() != null) product.setInStock(request.getInStock());
        if (request.getFeatured() != null) product.setFeatured(request.getFeatured());

        Product savedProduct = productRepository.save(product);
        return ProductDTO.fromEntity(savedProduct);
    }

    @Transactional
    public void deleteProduct(Long id) {
        if (!productRepository.existsById(id)) {
            throw new ResourceNotFoundException("Product not found with id: " + id);
        }
        productRepository.deleteById(id);
    }

    public long countProducts() {
        return productRepository.countProducts();
    }
}

