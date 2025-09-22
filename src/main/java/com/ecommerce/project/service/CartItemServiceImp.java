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




@Service
public class CartItemServiceImp implements CartItemService{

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
    @Autowired
    CartService cartService;

    @Override
    public void deleteCartItemFromCart(Long cartId, Long productId){
        User user = authUtil.getCurrentUser();

        // we used this cart just to get the cart id
        Cart cart = cartRepository.findCartByUserEmail(user.getUserEmail());

        // always try to take the cart from the repo as it makes sure that you always work with saved and
        // consistent data
        Cart myCart = cartService.getCartByUser(user.getUserEmail(), cartId);

        if(myCart==null){
            throw new ResourcesNotFoundException("Cart","ProductId",Long.toString(productId));
        }

        //we check weather the user's cart contains this product
        CartItem cartItem = cartItemRepository.findByCartIdAndProductId(cartId,productId);
        if(cartItem == null){
            throw new ResourcesNotFoundException("Cart","ProductId",Long.toString(productId));
        }
        myCart.setTotalPrice(myCart.getTotalPrice() - (cartItem.getPrice() * cartItem.getQuantity()));

        cartItemRepository.deleteCartItemByCartIdAndProductId(cartId,productId);
        cartRepository.save(myCart);
    }
    @Override
    public Cart updateUserCartItem(Long productId, Integer quantity){
        System.out.println(productId);
        User user = authUtil.getCurrentUser();

        // we used this cart just to get the cart id
        Cart cart = cartRepository.findCartByUserEmail(user.getUserEmail());
        Long cartId = cart.getCartId();

        // always try to take the cart from the repo as it makes sure that you always work with saved and
        // consistent data
        Cart myCart = cartService.getCartByUser(user.getUserEmail(), cartId);

        if(myCart==null){
            throw new ResourcesNotFoundException("Cart","ProductId",Long.toString(productId));
        }

        //getting product
        Products product = productRepository.findById(productId).orElseThrow(
                ()-> new ResourcesNotFoundException("product", "productId", Long.toString(productId)));

        // if the product count is zero
        if(product.getProductQuantity() == 0){
            throw new ApiException("The product that you are trying to update is not available");
        }

        // if the product quantity is less than what they have requested for
        if(product.getProductQuantity() < quantity){
            throw new ApiException("The product that you are trying to update is not available" +
                    " try to get product within this limit: " + quantity);
        }

        //we check weather the user's cart contains this product
        CartItem cartItem = cartItemRepository.findByCartIdAndProductId(cartId,productId);

        if(cartItem == null){
            throw new ApiException("The product is not in you cart");
        }

        cartItem.setQuantity(cartItem.getQuantity() + quantity);
        myCart.setTotalPrice(myCart.getTotalPrice() + (cartItem.getPrice() * quantity));

        cartItemRepository.save(cartItem);
        if(cartItem.getQuantity() == 0){
            cartItemRepository.delete(cartItem);
        }
        return cartRepository.save(myCart);
    }
}
