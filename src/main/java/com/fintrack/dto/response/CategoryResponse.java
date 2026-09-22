package com.fintrack.dto.response;

import com.fintrack.entity.Category;
import com.fintrack.entity.CategoryType;

public class CategoryResponse {

    private Long id;
    private String name;
    private CategoryType type;
    private boolean isDefault;

    public CategoryResponse() {
    }

    public CategoryResponse(Long id, String name, CategoryType type, boolean isDefault) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.isDefault = isDefault;
    }

    public static CategoryResponse fromEntity(Category category) {
        return new CategoryResponse(
                category.getId(),
                category.getName(),
                category.getType(),
                category.isDefault()
        );
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public CategoryType getType() {
        return type;
    }

    public void setType(CategoryType type) {
        this.type = type;
    }

    public boolean isDefault() {
        return isDefault;
    }

    public void setDefault(boolean aDefault) {
        isDefault = aDefault;
    }
}
