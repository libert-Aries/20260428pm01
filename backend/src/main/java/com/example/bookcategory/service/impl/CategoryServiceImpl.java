package com.example.bookcategory.service.impl;

import com.example.bookcategory.entity.Category;
import com.example.bookcategory.repository.CategoryRepository;
import com.example.bookcategory.service.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class CategoryServiceImpl implements CategoryService {

    @Autowired
    private CategoryRepository categoryRepository;

    @Override
    @Transactional(readOnly = true)
    public List<Category> getAllCategories() {
        return categoryRepository.findByParentIsNullOrderByIdAsc();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Category> getCategoryById(Long id) {
        return categoryRepository.findById(id);
    }

    @Override
    public Category createCategory(Category category) {
        if (categoryRepository.existsByName(category.getName())) {
            throw new RuntimeException("分类名称已存在: " + category.getName());
        }
        return categoryRepository.save(category);
    }

    @Override
    public Category updateCategory(Long id, Category category) {
        Optional<Category> existingOpt = categoryRepository.findById(id);
        if (existingOpt.isEmpty()) {
            throw new RuntimeException("分类不存在，ID: " + id);
        }
        
        Category existing = existingOpt.get();
        
        if (!existing.getName().equals(category.getName()) 
                && categoryRepository.existsByName(category.getName())) {
            throw new RuntimeException("分类名称已存在: " + category.getName());
        }
        
        existing.setName(category.getName());
        existing.setDescription(category.getDescription());
        
        if (category.getParent() != null && category.getParent().getId() != null) {
            Optional<Category> parentOpt = categoryRepository.findById(category.getParent().getId());
            parentOpt.ifPresent(existing::setParent);
        } else {
            existing.setParent(null);
        }
        
        return categoryRepository.save(existing);
    }

    @Override
    public void deleteCategory(Long id) {
        if (!categoryRepository.existsById(id)) {
            throw new RuntimeException("分类不存在，ID: " + id);
        }
        categoryRepository.deleteById(id);
    }
}