package com.ecommerce.project.payload;

import com.ecommerce.project.model.CartItem;
import com.ecommerce.project.model.User;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CartDTO {
    public Long cartId;
    public User user;
    public Double totalPrice = 0.0;
    public List<CartItemDTO> cartItems = new ArrayList<>();
}
