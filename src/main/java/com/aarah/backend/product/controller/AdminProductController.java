package com.aarah.backend.product.controller;

import com.aarah.backend.product.dto.AdminProductResponse;
import com.aarah.backend.product.dto.AdminProductCreateRequest;
import com.aarah.backend.product.dto.ProductResponse;
import com.aarah.backend.product.service.ProductService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Admin product catalog APIs.
 */
@RestController
@RequestMapping("/api/admin/products")
public class AdminProductController {

    private final ProductService productService;

    public AdminProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    public List<AdminProductResponse> list() {
        return productService.listAllProductsForAdmin();
    }

    @GetMapping("/{id}")
    public AdminProductResponse get(@PathVariable Long id) {
        return productService.getAdminProduct(id);
    }

    @PostMapping
    public ProductResponse create(@RequestBody AdminProductCreateRequest request) {
        return productService.createFullProduct(request);
    }

    @PatchMapping
    public ProductResponse patch(@RequestBody AdminProductCreateRequest request) {
        return productService.updateFullProduct(request);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        productService.deleteProduct(id);
    }
}
