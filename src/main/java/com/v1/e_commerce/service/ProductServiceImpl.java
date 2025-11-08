package com.v1.e_commerce.service;

import com.v1.e_commerce.dto.ProductDTO;
import com.v1.e_commerce.dto.ProductResponse;
import com.v1.e_commerce.exception.ApiException;
import com.v1.e_commerce.model.Category;
import com.v1.e_commerce.model.Product;
import com.v1.e_commerce.repository.CategoryRepository;
import com.v1.e_commerce.repository.ProductRepository;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;


@Service
public class ProductServiceImpl implements ProductService{

    @Autowired
    ProductRepository productRepository;

    @Autowired
    CategoryRepository categoryRepository;

    @Autowired
    ModelMapper modelMapper;

    @Autowired
    FileService fileService;

    @Value("$project.image")
    private String path;


    @Override
    public ProductDTO addProduct(ProductDTO productDTO, Long category_id) {
        if(productDTO.getQuantity() <= 0){
            throw new ApiException("Product quantity");
        }
        Product product = modelMapper.map(productDTO,Product.class);
        Product saveProduct = productRepository.findByProductName(product.getProductName());
        if(saveProduct != null){
            throw new ApiException("product with same same already exist");
        }
        Category category = categoryRepository.findById(category_id)
                .orElseThrow(()->new ApiException("No category exist with this id:"+category_id));
        product.setCategory(category);
        double specialPrice = product.getPrice() - ((product.getDiscount() * 0.01) * product.getPrice());
        product.setSpecialPrice(specialPrice);
        Product _saveProduct = productRepository.save(product);
        return modelMapper.map(_saveProduct,ProductDTO.class);
    }

    @Override
    public ProductResponse getProductByCategory(Long category_id,Integer pageNumber, Integer pageSize, String sortBy, String sortOrder) {
        Sort sortByAndOrder = sortOrder.equalsIgnoreCase("acs")? Sort.by(sortBy).ascending():
                Sort.by(sortBy).descending();
        Pageable pageDetails = PageRequest.of(pageNumber,pageSize, sortByAndOrder);
        Category category = categoryRepository.findById(category_id)
                .orElseThrow(()->new ApiException("No category exist with this id:"+category_id));
        Page<Product> productPage = productRepository.findByCategoryOrderByPriceAsc(category,pageDetails);
        List<ProductDTO> productDTOs = productPage.stream().map((product)->modelMapper.map(product,ProductDTO.class))
                .toList();
        ProductResponse productResponse = new ProductResponse();
        productResponse.setContent(productDTOs);
        productResponse.setPageNumber(pageNumber);
        productResponse.setLastPage(productPage.isLast());
        productResponse.setPageSize(pageSize);
        productResponse.setTotalPages(productPage.getTotalPages());
        productResponse.setTotalElement(productPage.getTotalElements());
        return productResponse;


    }

    @Override
    public ProductResponse getAllProducts(
            Integer pageNumber, Integer pageSize, String sortBy, String sortOrder
    ) {
        Sort sortByAndOrder = sortOrder.equalsIgnoreCase("acs")? Sort.by(sortBy).ascending():
                Sort.by(sortBy).descending();
        Pageable pageDetails = PageRequest.of(pageNumber,pageSize, sortByAndOrder);
        Page<Product> productPage = productRepository.findAll(pageDetails);
        List<Product> productList = productPage.getContent();
        if(productList.isEmpty()){
            throw new ApiException("Products not created!");
        }
        List<ProductDTO> productDTOs = productList.stream().map((product)->modelMapper.map(product,ProductDTO.class))
                .toList();
        ProductResponse productResponse = new ProductResponse();
        productResponse.setContent(productDTOs);
        productResponse.setPageNumber(pageNumber);
        productResponse.setLastPage(productPage.isLast());
        productResponse.setPageSize(pageSize);
        productResponse.setTotalPages(productPage.getTotalPages());
        productResponse.setTotalElement(productPage.getTotalElements());
        return productResponse;
    }

    @Override
    public ProductResponse searchByKeyword(String keyword,Integer pageNumber, Integer pageSize, String sortBy, String sortOrder) {
        Sort sortByAndOrder = sortOrder.equalsIgnoreCase("acs")? Sort.by(sortBy).ascending():
                Sort.by(sortBy).descending();
        Pageable pageDetails = PageRequest.of(pageNumber,pageSize, sortByAndOrder);
        Page<Product> productPage = productRepository.findByProductNameLikeIgnoreCase('%' + keyword + '%',pageDetails);
        List<ProductDTO> productDTOs = productPage.stream().map((product)->modelMapper.map(product,ProductDTO.class))
                .toList();
        ProductResponse productResponse = new ProductResponse();
        productResponse.setContent(productDTOs);
        productResponse.setPageNumber(pageNumber);
        productResponse.setLastPage(productPage.isLast());
        productResponse.setPageSize(pageSize);
        productResponse.setTotalPages(productPage.getTotalPages());
        productResponse.setTotalElement(productPage.getTotalElements());
        return productResponse;
    }

    @Override
    public ProductDTO deleteProduct(Long productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(()->new ApiException("no product present with id:"+productId));
        productRepository.delete(product);

        return modelMapper.map(product,ProductDTO.class);
    }

    @Override
    public ProductDTO updateProduct(ProductDTO productDTO, Long productId, Long categoryId) {
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ApiException("No category exist with this id: " + categoryId));

        Product existingProduct = productRepository.findById(productId)
                .orElseThrow(() -> new ApiException("No product present with id: " + productId));

        // Update only the necessary fields
        existingProduct.setProductName(productDTO.getProductName());
        existingProduct.setPrice(productDTO.getPrice());
        existingProduct.setDiscount(productDTO.getDiscount());
        existingProduct.setProductDescription(productDTO.getProductDescription());
        existingProduct.setImage(productDTO.getImage());
        existingProduct.setCategory(category);

        // Recalculate special price
        double specialPrice = existingProduct.getPrice() -
                ((existingProduct.getDiscount() * 0.01) * existingProduct.getPrice());
        existingProduct.setSpecialPrice(specialPrice);

        Product updated = productRepository.save(existingProduct);

        return modelMapper.map(updated, ProductDTO.class);
    }

    @Override
    public ProductDTO updateProductImage(Long productId, MultipartFile image) throws IOException {
        // Get The product from db
        Product productFromDb = productRepository.findById(productId).orElseThrow(
                ()-> new ApiException("no product has found with this id:"+productId)
        );
        // Upload image to server or directory
        // Get the filename of uploaded image
        String fileName = fileService.uploadImage(path, image);
        // Updating the new file the product
        productFromDb.setImage(fileName);
        // Save the updated Product
        Product updatedProduct = productRepository.save(productFromDb);
        // return productDTO
        return modelMapper.map(updatedProduct, ProductDTO.class);



    }


}
