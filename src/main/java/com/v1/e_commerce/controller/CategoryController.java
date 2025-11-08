package com.v1.e_commerce.controller;


import com.v1.e_commerce.config.AppConstant;
import com.v1.e_commerce.dto.ApiResponseDTO;
import com.v1.e_commerce.dto.CategoryDTO;
import com.v1.e_commerce.dto.CategoryResponseDTO;
import com.v1.e_commerce.service.CategoryService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v0/api")
public class CategoryController {

    @Autowired
    private CategoryService categoryService;

    @GetMapping("/public/getCategory")
    public ResponseEntity<CategoryResponseDTO> getCategory(
            @RequestParam(name = "pageNumber", defaultValue = AppConstant.PAGE_NUMBER, required = false) Integer pageNumber,
            @RequestParam(name = "pageSize", defaultValue = AppConstant.PAGE_SIZE, required = false) Integer pageSize,
            @RequestParam(name = "sortBy", defaultValue = AppConstant.SORT_CATEGORIES_BY, required = false) String sortedBy,
            @RequestParam(name = "sortOrder", defaultValue = AppConstant.SORT_CATEGORIES_ORDER, required = false) String sortOrder

    ){
        CategoryResponseDTO categoryResponseDTO = categoryService.getCategory(pageNumber,pageSize,sortedBy,sortOrder);

        return new ResponseEntity<>(categoryResponseDTO, HttpStatus.OK);
    }

    @PostMapping("/public/createCategory")
    public ResponseEntity<CategoryDTO> createCategory(@Valid @RequestBody CategoryDTO categoryDTO){
        CategoryDTO categoryDTO1 = categoryService.createCategoryService(categoryDTO);

        return  new ResponseEntity<>(categoryDTO1, HttpStatus.CREATED);
    }

    @DeleteMapping("/deleteCategory/{id}")
    public ResponseEntity<ApiResponseDTO> deleteCategory(@PathVariable Long id){
        CategoryDTO categoryDTO = categoryService.deleteCategory(id);
        ApiResponseDTO apiResponseDTO = new ApiResponseDTO("Category Deleted Successfully", true);
        return new ResponseEntity<>(apiResponseDTO,HttpStatus.OK);
    }

    @PutMapping("/updateCategory/{id}")
    public ResponseEntity<ApiResponseDTO> updateCategory(@Valid @RequestBody CategoryDTO categoryDTO, @PathVariable Long id){
        CategoryDTO categoryDTO1 = categoryService.updateCategory(categoryDTO, id);
        ApiResponseDTO apiResponseDTO = new ApiResponseDTO(
                String.format("Category updated Successfully with id:%s", id),
                true
        );

        return new ResponseEntity<>(apiResponseDTO, HttpStatus.OK);
    }

}
