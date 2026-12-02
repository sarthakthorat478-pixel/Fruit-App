package com.fruitshop.service;

import com.fruitshop.dto.CategoryRequest;
import com.fruitshop.dto.CategoryResponse;
import com.fruitshop.exception.BadRequestException;
import com.fruitshop.exception.ResourceNotFoundException;
import com.fruitshop.model.Category;
import com.fruitshop.repository.CategoryRepository;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    public List<CategoryResponse> listActive() {
        return categoryRepository.findByActiveTrue().stream().map(CategoryResponse::from).toList();
    }

    public List<CategoryResponse> listAll() {
        return categoryRepository.findAll().stream().map(CategoryResponse::from).toList();
    }

    public CategoryResponse create(CategoryRequest req) {
        if (categoryRepository.existsByNameIgnoreCase(req.name())) {
            throw new BadRequestException("A category named '" + req.name() + "' already exists");
        }
        Category c = new Category();
        apply(c, req);
        return CategoryResponse.from(categoryRepository.save(c));
    }

    public CategoryResponse update(Long id, CategoryRequest req) {
        Category c = find(id);
        apply(c, req);
        return CategoryResponse.from(categoryRepository.save(c));
    }

    public void delete(Long id) {
        categoryRepository.delete(find(id));
    }

    private Category find(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id " + id));
    }

    private void apply(Category c, CategoryRequest req) {
        c.setName(req.name());
        c.setDescription(req.description());
        c.setImageUrl(req.imageUrl());
        if (req.active() != null) {
            c.setActive(req.active());
        }
    }
}
