package com.aarah.backend.category.mapper;

import com.aarah.backend.category.dto.CategoryResponse;
import com.aarah.backend.category.entity.Category;

/**
 * Utility class used to convert Category entity
 * to CategoryResponse DTO.
 *
 * This helps avoid exposing internal entity structure.
 */
public class CategoryMapper {

    /**
     * Converts Category entity into CategoryResponse DTO.
     *
     * @param category category entity
     * @return category response DTO
     */
    public static CategoryResponse toResponse(Category category) {

        Long parentId = null;

        if (category.getParent() != null) {
            parentId = category.getParent().getId();
        }

        return new CategoryResponse(
                category.getId(),
                category.getName(),
                category.getSlug(),
                category.getDescription(),
                parentId,
                category.getIsActive()
        );
    }
}