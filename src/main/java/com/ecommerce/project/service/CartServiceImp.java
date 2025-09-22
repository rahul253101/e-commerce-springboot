package com.ecommerce.project.service;

import com.ecommerce.project.exception.ApiException;
import com.ecommerce.project.exception.ResourcesNotFoundException;
import com.ecommerce.project.model.Cart;
import com.ecommerce.project.model.CartItem;
import com.ecommerce.project.model.Products;
import com.ecommerce.project.model.User;
import com.ecommerce.project.repository.CartItemRepository;
import com.ecommerce.project.repository.CartRepository;
import com.ecommerce.project.repository.ProductRepository;
import com.ecommerce.project.repository.UserRepository;
import com.ecommerce.project.util.AuthUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@Service
public class CartServiceImp implements CartService{

    @Autowired
    UserRepository userRepository;
    @Autowired
    ProductRepository productRepository;
    @Autowired
    CartRepository cartRepository;
    @Autowired
    AuthUtil authUtil;
    @Autowired
    CartItemRepository cartItemRepository;

    @Override
    public Cart addProductToCart(Long productId,Integer quantity){
        User user = authUtil.getCurrentUser();
        Cart myCart = cartRepository.findCartByUserEmail(user.getUserEmail());

        if(myCart == null){
            myCart = new Cart();
            myCart.setUser(user);
            myCart.setTotalPrice(0.0);
            cartRepository.save(myCart);
            user.setCart(myCart);
            userRepository.save(user);
        }

        //product exists??
        Products product = productRepository.findById(productId)
                .orElseThrow(()->new ResourcesNotFoundException("productId", String.valueOf(productId),"product"));

        //quantity exists??
        if(product.getProductQuantity() < quantity){
            throw new ApiException("The product you asked for is less compared to the quantity you have asked!!");
        }

        //if same product exists within the cart
        Cart productExists = cartRepository.findByCartIdAndProductId(myCart.getCartId(),productId);

        if(productExists != null){
            throw new ApiException("The product you asked already exists in your cart");
        }

        //creating cart item:
        CartItem cartItem;
        cartItem = new CartItem();
        cartItem.setCart(user.getCart());
        cartItem.setProduct(product);
        cartItem.setPrice(product.getProductSpecialPrice());
        cartItem.setDiscount(product.getProductDiscount());
        cartItem.setQuantity(quantity);
        cartItemRepository.save(cartItem);

        //adding cartItem to the cart
        List<CartItem> cartItems = myCart.getCartItems();
        cartItems.add(cartItem);
        myCart.setCartItems(cartItems);
        myCart.setTotalPrice(myCart.getTotalPrice() + (cartItem.getPrice() * quantity));
        System.out.println(myCart.getTotalPrice());
        cartRepository.save(myCart);

        return myCart;

    }
    @Override
    public List<Cart> getAllCarts() {
        List<Cart> carts = cartRepository.findAll();
        if(carts.isEmpty()){
            throw new ResourcesNotFoundException("cart","cartId","All");
        }
        return carts;
    }
    @Override
    public Cart getCartByUser(String emailId, Long cartId) {
        Cart cart = cartRepository.findCartByUserEmailIdAndCartId(emailId,cartId);
        if(cart == null){
            throw new ResourcesNotFoundException("cart","cartId",Long.toString(cartId));
        }
        return cart;
    }



}
