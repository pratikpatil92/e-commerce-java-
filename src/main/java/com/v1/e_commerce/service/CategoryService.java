package com.v1.e_commerce.service;

import com.v1.e_commerce.dto.CategoryDTO;
import com.v1.e_commerce.dto.CategoryResponseDTO;
import org.springframework.stereotype.Service;


public interface CategoryService {

    CategoryResponseDTO getCategory(Integer pageNumber, Integer pageSize, String sortBy, String sortOrder);
    CategoryDTO createCategoryService(CategoryDTO categoryDTO);
    CategoryDTO deleteCategory(Long id);
    CategoryDTO updateCategory(CategoryDTO categoryDTO,Long id);

}
