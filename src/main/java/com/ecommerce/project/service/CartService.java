package com.ecommerce.project.service;

import com.ecommerce.project.model.Cart;

import java.util.List;

public interface CartService {
    Cart addProductToCart(Long productId, Integer quantity);

    Cart getCartByUser(String emailId, Long cartId);

    List<Cart> getAllCarts();


}
