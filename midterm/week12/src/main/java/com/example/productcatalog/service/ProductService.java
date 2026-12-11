package com.example.productcatalog.service;

import com.example.productcatalog.dto.ProductRequestDTO;
import com.example.productcatalog.dto.ProductResponseDTO;
import com.example.productcatalog.exception.ConflictException;
import com.example.productcatalog.exception.ResourceNotFoundException;
import com.example.productcatalog.model.Category;
import com.example.productcatalog.model.Product;
import com.example.productcatalog.model.ProductStatus;
import com.example.productcatalog.repository.CategoryRepository;
import com.example.productcatalog.repository.ProductRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProductService {

    private static final int MAX_PAGE_SIZE = 50;

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    public ProductService(ProductRepository productRepository, CategoryRepository categoryRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }

    @Transactional(readOnly = true)
    public Page<ProductResponseDTO> getProducts(Pageable pageable, Long categoryId, ProductStatus status) {
        int safeSize = Math.min(pageable.getPageSize(), MAX_PAGE_SIZE);
        Pageable safePageable = PageRequest.of(pageable.getPageNumber(), safeSize, pageable.getSort());

        if (categoryId != null) {
            if (!categoryRepository.existsById(categoryId)) {
                throw new ResourceNotFoundException("Category not found with ID " + categoryId + ".");
            }

            if (status != null) {
                return productRepository.findByCategory_IdAndStatus(categoryId, status, safePageable)
                        .map(this::toResponse);
            }

            return productRepository.findByCategory_Id(categoryId, safePageable).map(this::toResponse);
        }

        if (status != null) {
            return productRepository.findByStatus(status, safePageable).map(this::toResponse);
        }

        return productRepository.findAll(safePageable).map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public ProductResponseDTO getProductById(Long id) {
        return toResponse(findProduct(id));
    }

    @Transactional
    public ProductResponseDTO createProduct(ProductRequestDTO request) {
        if (productRepository.existsBySku(request.getSku())) {
            throw new ConflictException("A product with this SKU already exists.");
        }

        Category category = findCategory(request.getCategoryId());
        Product product = new Product();
        applyRequest(product, request, category);
        return toResponse(productRepository.saveAndFlush(product));
    }

    @Transactional
    public ProductResponseDTO updateProduct(Long id, ProductRequestDTO request) {
        Product product = findProduct(id);

        if (productRepository.existsBySku(request.getSku()) && !request.getSku().equals(product.getSku())) {
            throw new ConflictException("A product with this SKU already exists.");
        }

        Category category = findCategory(request.getCategoryId());
        applyRequest(product, request, category);
        return toResponse(productRepository.saveAndFlush(product));
    }

    @Transactional
    public void deleteProduct(Long id) {
        Product product = findProduct(id);
        productRepository.delete(product);
    }

    private Product findProduct(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with ID " + id + "."));
    }

    private Category findCategory(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with ID " + id + "."));
    }

    private void applyRequest(Product product, ProductRequestDTO request, Category category) {
        product.setName(request.getName().trim());
        product.setSku(request.getSku());
        product.setPrice(request.getPrice());
        product.setStockQuantity(request.getStockQuantity());
        product.setStatus(request.getStatus() == null ? ProductStatus.ACTIVE : request.getStatus());
        product.setCategory(category);
    }

    private ProductResponseDTO toResponse(Product product) {
        return new ProductResponseDTO(
                product.getId(),
                product.getName(),
                product.getSku(),
                product.getPrice(),
                product.getStockQuantity(),
                product.getStatus(),
                product.getCategory().getId(),
                product.getCategory().getName()
        );
    }
}
