package com.ecommerce.project.service;

import com.ecommerce.project.model.Cart;

public interface CartItemService {
    void deleteCartItemFromCart(Long cartId, Long productId);
    Cart updateUserCartItem(Long productId, Integer quantity);
}
