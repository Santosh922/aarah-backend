package com.aarah.backend.category.dto;

/**
 * Lightweight DTO used inside product responses.
 */
public class CategorySummary {

    private Long id;
    private String name;

    public CategorySummary(Long id, String name) {
        this.id = id;
        this.name = name;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }
}