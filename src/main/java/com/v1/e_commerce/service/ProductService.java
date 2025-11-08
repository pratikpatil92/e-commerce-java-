package com.v1.e_commerce.service;

import com.v1.e_commerce.dto.ProductDTO;
import com.v1.e_commerce.dto.ProductResponse;
import com.v1.e_commerce.model.Product;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

public interface ProductService {
    ProductDTO addProduct(ProductDTO product, Long category_id);
    ProductResponse getProductByCategory(Long category_id,Integer pageNumber, Integer pageSize, String sortBy, String sortOrder);

    ProductResponse getAllProducts(Integer pageNumber, Integer pageSize, String sortBy, String sortOrder);

    ProductResponse searchByKeyword(String keyword,Integer pageNumber, Integer pageSize, String sortBy, String sortOrder);

    ProductDTO deleteProduct(Long productId);

    ProductDTO updateProduct(ProductDTO product, Long productId, Long categoryId);

    ProductDTO updateProductImage(Long productId, MultipartFile image) throws IOException;
}
