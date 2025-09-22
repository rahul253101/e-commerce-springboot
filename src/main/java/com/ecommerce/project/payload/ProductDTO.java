package com.ecommerce.project.payload;


import com.ecommerce.project.model.Categories;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProductDTO {
    Long productId;
    @NotBlank
    @Size(min=3, message = "The value must least contain 3 characters!!")
    String productName;
    @Size(min=5, message = "The value must least contain 5 characters!!")
    String productDescription;
    String productImage;
    @NotNull
    Long productQuantity;
    @NotNull
    Double productDiscount;
    @NotNull
    Double productPrice;

    Categories productCategory;

}
