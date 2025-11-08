package com.v1.e_commerce.controller;

import com.v1.e_commerce.config.AppConstant;
import com.v1.e_commerce.dto.ApiResponseDTO;
import com.v1.e_commerce.dto.ProductDTO;
import com.v1.e_commerce.dto.ProductResponse;
import com.v1.e_commerce.model.Product;
import com.v1.e_commerce.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/v0/api")
public class ProductController {

    @Autowired
    ProductService productService;

    @PostMapping("/admin/categories/{categoryId}/product")
    public ResponseEntity<ProductDTO> addProduct(@Valid @RequestBody ProductDTO product,
                                                 @PathVariable Long categoryId){
    ProductDTO productDTO=productService.addProduct(product,categoryId);
        return new ResponseEntity<>(productDTO, HttpStatus.CREATED);
    }

    @GetMapping("/public/categories/{categoryId}/product")
    public ResponseEntity<ProductResponse> getProductByCategory(
            @PathVariable Long categoryId,
            @RequestParam(name = "pageNumber", defaultValue = AppConstant.PAGE_NUMBER, required = false) Integer pageNumber,
            @RequestParam(name = "pageSize", defaultValue = AppConstant.PAGE_SIZE, required = false) Integer pageSize,
            @RequestParam(name = "sortBy", defaultValue = AppConstant.SORT_PRODUCT_BY, required = false) String sortedBy,
            @RequestParam(name = "sortOrder", defaultValue = AppConstant.SORT_CATEGORIES_ORDER, required = false) String sortOrder
    ){
        ProductResponse productResponse = productService.getProductByCategory(categoryId,pageNumber,pageSize,sortedBy,sortOrder);
        return new ResponseEntity<>(productResponse, HttpStatus.OK);
    }

    @GetMapping("/public/products/keyword/{keyword}")
    public ResponseEntity<ProductResponse> getProductByCategory(
            @PathVariable String keyword,
            @RequestParam(name = "pageNumber", defaultValue = AppConstant.PAGE_NUMBER, required = false) Integer pageNumber,
            @RequestParam(name = "pageSize", defaultValue = AppConstant.PAGE_SIZE, required = false) Integer pageSize,
            @RequestParam(name = "sortBy", defaultValue = AppConstant.SORT_PRODUCT_BY, required = false) String sortedBy,
            @RequestParam(name = "sortOrder", defaultValue = AppConstant.SORT_CATEGORIES_ORDER, required = false) String sortOrder
    ){
        ProductResponse productResponse = productService.searchByKeyword(keyword,pageNumber,pageSize,sortedBy,sortOrder);
        return new ResponseEntity<>(productResponse, HttpStatus.OK);
    }

    @GetMapping("/public/products")
    public ResponseEntity<ProductResponse> getAllProducts(
            @RequestParam(name = "pageNumber", defaultValue = AppConstant.PAGE_NUMBER, required = false) Integer pageNumber,
            @RequestParam(name = "pageSize", defaultValue = AppConstant.PAGE_SIZE, required = false) Integer pageSize,
            @RequestParam(name = "sortBy", defaultValue = AppConstant.SORT_PRODUCT_BY, required = false) String sortedBy,
            @RequestParam(name = "sortOrder", defaultValue = AppConstant.SORT_CATEGORIES_ORDER, required = false) String sortOrder
    ){
        ProductResponse productResponse = productService.getAllProducts(pageNumber,pageSize,sortedBy,sortOrder);
        return new ResponseEntity<>(productResponse, HttpStatus.OK);
    }

    @DeleteMapping("/admin/deleteProduct/{productId}")
    public ResponseEntity<ApiResponseDTO> deleteProduct(@PathVariable Long productId){
        ProductDTO productDTO = productService.deleteProduct(productId);
        ApiResponseDTO apiResponseDTO = new ApiResponseDTO("product deleted successfully",true);
        return new ResponseEntity<>(apiResponseDTO,HttpStatus.OK);
    }


    @PutMapping("/admin/updateProduct/{categoryId}/{productId}")
    public ResponseEntity<ApiResponseDTO> updateProduct(@RequestBody ProductDTO product,@PathVariable Long productId,
                                                        @PathVariable Long categoryId){
        ProductDTO productDTO = productService.updateProduct(product,productId, categoryId);
        ApiResponseDTO apiResponseDTO = new ApiResponseDTO("product updated successfully",true);
        return new ResponseEntity<>(apiResponseDTO,HttpStatus.OK);
    }

    @PutMapping("admin/product/{productId}/image")
    public ResponseEntity<ApiResponseDTO> updateProductImage(
            @PathVariable Long productId,
            @RequestParam("image")MultipartFile image
            ) throws IOException {
        ProductDTO productDTO = productService.updateProductImage(productId, image);
        ApiResponseDTO apiResponseDTO = new ApiResponseDTO(String.format("product image uploaded with id %s successfully",productId),true);
        return new ResponseEntity<>(apiResponseDTO,HttpStatus.OK);
    }
}
