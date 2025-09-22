package com.ecommerce.project.payload;

import com.ecommerce.project.model.Cart;
import com.ecommerce.project.model.Products;
import jakarta.persistence.OneToMany;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CartItemDTO {
    public Long cartItemId;
    public Cart cart;
    public Double discount = 0.0;
    public Double price = 0.0;
    public Integer quantity = 0;
    ProductDTO product;
}
