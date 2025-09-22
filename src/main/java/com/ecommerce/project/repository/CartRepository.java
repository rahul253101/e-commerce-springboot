package com.ecommerce.project.repository;

import com.ecommerce.project.model.Cart;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.List;


public interface CartRepository extends JpaRepository<Cart,Long> {

    @Query("SELECT c FROM Cart c JOIN CartItem ci on c.cartId = ci.cart.cartId  WHERE c.cartId = ?1 AND ci.product.productId = ?2")
    Cart findByCartIdAndProductId(Long cartId, Long productId);

    @Query("Select c from Cart c where c.user.userEmail = ?1")
    Cart findCartByUserEmail(String userEmail);

    @Query("Select c from Cart c where c.user.userEmail = ?1 and c.cartId = ?2")
    Cart findCartByUserEmailIdAndCartId(String userEmail, Long cartId);

    @Query("SELECT c FROM Cart c JOIN FETCH c.cartItems ci WHERE ci.product.productId = ?1")
    List<Cart> findCartByProductId(Long productId);

    @Modifying
    @Query("DELETE FROM CartItem ci WHERE ci.cart.cartId = ?1 AND ci.product.productId = ?2")
    int deleteByCartIdAndProductId(Long cartId, Long productId);

    @Modifying
    @Query("DELETE FROM Cart c Where c.cartId = ?1")
    void deleteCart(Long cartId);

}
