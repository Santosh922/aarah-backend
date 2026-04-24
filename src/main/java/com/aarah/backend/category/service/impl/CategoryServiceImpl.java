package com.aarah.backend.category.service.impl;

import com.aarah.backend.category.dto.CategoryPatchRequest;
import com.aarah.backend.category.dto.CategoryRequest;
import com.aarah.backend.category.dto.CategoryResponse;
import com.aarah.backend.category.entity.Category;
import com.aarah.backend.category.mapper.CategoryMapper;
import com.aarah.backend.category.repository.CategoryRepository;
import com.aarah.backend.category.service.CategoryService;
import com.aarah.backend.exception.DuplicateResourceException;
import com.aarah.backend.exception.ResourceNotFoundException;
import com.aarah.backend.product.repository.ProductRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    public CategoryServiceImpl(CategoryRepository categoryRepository, ProductRepository productRepository) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
    }

    @Override
    public CategoryResponse createCategory(CategoryRequest request) {

        if (categoryRepository.existsByName(request.getName())) {
            throw new DuplicateResourceException("Category already exists");
        }

        Category parent = null;

        if (request.getParentId() != null) {
            parent = categoryRepository.findById(request.getParentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Parent category not found"));
        }

        Category category = new Category();

        category.setName(request.getName());
        category.setSlug(generateSlug(request.getName()));
        category.setDescription(request.getDescription());
        category.setParent(parent);
        category.setIsActive(true);
        Category saved = categoryRepository.save(category);

        long productCount = productRepository.countByCategoryId(saved.getId());
        return CategoryMapper.toResponse(saved, productCount);
    }

    @Override
    public CategoryResponse updateCategory(Long id, CategoryRequest request) {

        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));

        category.setName(request.getName());
        category.setSlug(generateSlug(request.getName()));
        category.setDescription(request.getDescription());

        if (request.getParentId() != null) {

            Category parent = categoryRepository.findById(request.getParentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Parent category not found"));

            category.setParent(parent);
        }

        Category updated = categoryRepository.save(category);

        long productCount = productRepository.countByCategoryId(updated.getId());
        return CategoryMapper.toResponse(updated, productCount);
    }

    @Override
    public CategoryResponse getCategory(Long id) {

        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));

        if (!category.getIsActive()) {
            throw new ResourceNotFoundException("Category not found");
        }

        long productCount = productRepository.countByCategoryId(category.getId());
        return CategoryMapper.toResponse(category, productCount);
    }

    @Override
    public List<CategoryResponse> getAllCategories() {

        return categoryRepository.findAll()
                .stream()
                .map(category -> CategoryMapper.toResponse(
                        category,
                        productRepository.countByCategoryId(category.getId())
                ))
                .toList();
    }

    @Override
    public void deleteCategory(Long id) {

        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));

        category.setIsActive(false);

        categoryRepository.save(category);
    }

    private String generateSlug(String name) {

        return name.toLowerCase()
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("(^-|-$)", "");
    }

    @Override
    public CategoryResponse patchCategory(CategoryPatchRequest request) {

        Category category = categoryRepository.findById(request.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));

        if (request.getName() != null) {
            category.setName(request.getName());
            category.setSlug(generateSlug(request.getName()));
        }
        if (request.getDescription() != null) {
            category.setDescription(request.getDescription());
        }
        if (request.getParentId() != null) {
            Category parent = categoryRepository.findById(request.getParentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Parent category not found"));
            category.setParent(parent);
        }
        if (request.getIsActive() != null) {
            category.setIsActive(request.getIsActive());
        }
        if (request.getImage() != null) {
            category.setImage(request.getImage());
        }
        if (request.getBannerImage() != null) {
            category.setBannerImage(request.getBannerImage());
        }

        Category saved = categoryRepository.save(category);
        long productCount = productRepository.countByCategoryId(saved.getId());
        return CategoryMapper.toResponse(saved, productCount);
    }
}