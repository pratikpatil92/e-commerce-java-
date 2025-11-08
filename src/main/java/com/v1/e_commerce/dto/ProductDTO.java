package com.v1.e_commerce.dto;

import jakarta.validation.constraints.NegativeOrZero;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.beans.factory.annotation.Value;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductDTO {
    private Long productId;

    @NotBlank
    private String productName;
    private String productDescription;
    private double discount;
    private String image;

    @NegativeOrZero
    private Integer quantity;
    private double price;
    private double specialPrice;
}
