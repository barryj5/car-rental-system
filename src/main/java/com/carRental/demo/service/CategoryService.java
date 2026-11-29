package com.carRental.demo.service;

import com.carRental.demo.entity.Category;
import com.carRental.demo.repository.CategoryRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository){
        this.categoryRepository = categoryRepository;
    }

    public List<Category> getAllCategories(){
        return categoryRepository.findAll();
    }

    public Category getCategoryById(Long id){
        return categoryRepository.findById(id)
                .orElseThrow(()->new RuntimeException("Category not found with Id " + id));
    }

    public Category saveCategory(Category category){
        String name = category.getName();
        if(categoryRepository.existsByName(name)){
            throw new RuntimeException("Category already exists");
        }

        return categoryRepository.save(category);
    }

    public void deleteCategory(Long id){
         categoryRepository.deleteById(id);
    }

    public Category updateCategory(Long id,Category updatedCategory){
        Category existing = getCategoryById(id);
        if(!(updatedCategory.getName().equals(existing.getName()))){
            if(categoryRepository.existsByName(updatedCategory.getName())){
                throw new RuntimeException("Category already exists");
            }
        }

        existing.setName(updatedCategory.getName());
        existing.setDescription(updatedCategory.getDescription());

        return categoryRepository.save(existing);
    }



}
