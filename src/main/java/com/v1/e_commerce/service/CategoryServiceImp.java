package com.v1.e_commerce.service;

import com.v1.e_commerce.dto.CategoryDTO;
import com.v1.e_commerce.dto.CategoryResponseDTO;
import com.v1.e_commerce.exception.ApiException;
import com.v1.e_commerce.model.Category;
import com.v1.e_commerce.repository.CategoryRepository;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
public class CategoryServiceImp implements CategoryService {

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private ModelMapper modelMapper;

    @Override
    public CategoryResponseDTO getCategory(Integer pageNumber, Integer pageSize, String sortBy, String sortOrder) {
        Sort sortByAndOrder = sortOrder.equalsIgnoreCase("acs")? Sort.by(sortBy).ascending():
                Sort.by(sortBy).descending();
        Pageable pageDetails = PageRequest.of(pageNumber,pageSize, sortByAndOrder);
        Page<Category> categoriePage = categoryRepository.findAll(pageDetails);
        List<Category> categories = categoriePage.getContent();
        if(categories.isEmpty()){
            throw new ApiException("Categories not created!");
        }
        List<CategoryDTO> categoryDTOS = categories.stream().map((category)->
                modelMapper.map(category,CategoryDTO.class)).toList();

        CategoryResponseDTO categoryResponseDTO = new CategoryResponseDTO();
        categoryResponseDTO.setContent(categoryDTOS);
        categoryResponseDTO.setPageNumber(pageNumber);
        categoryResponseDTO.setLastPage(categoriePage.isLast());
        categoryResponseDTO.setPageSize(pageSize);
        categoryResponseDTO.setTotalPages(categoriePage.getTotalPages());
        categoryResponseDTO.setTotalElement(categoriePage.getTotalElements());
        return categoryResponseDTO;
    }

    @Override
    public CategoryDTO createCategoryService(CategoryDTO categoryDTO) {
        Category category = modelMapper.map(categoryDTO, Category.class);
        Category saveCategory = categoryRepository.findByCategoryName(category.getCategoryName());
        if(saveCategory != null){
            throw new ApiException("Category with this name Already Exist");
        }

        Category _saveCategory = categoryRepository.save(category);

        return modelMapper.map(_saveCategory,CategoryDTO.class);
    }

    @Override
    public CategoryDTO deleteCategory(Long id) {
        Category category = categoryRepository.findById(id).orElseThrow(()->new ApiException("Category not exist by this id:"+id));
        categoryRepository.deleteById(id);

        return modelMapper.map(category, CategoryDTO.class);
    }

    @Override
    public CategoryDTO updateCategory(CategoryDTO categoryDTO, Long id) {
        Category savedCategory = categoryRepository.findById(id).orElseThrow(()->new ApiException("Category not exist by this id:"+id));
        Category category = modelMapper.map(categoryDTO, Category.class);
        category.setCategoryId(id);
        savedCategory = categoryRepository.save(category);

        return modelMapper.map(savedCategory, CategoryDTO.class);
    }
}
