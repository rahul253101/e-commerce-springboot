package com.ecommerce.project.util;

import com.ecommerce.project.exception.ApiException;
import com.ecommerce.project.exception.ResourcesNotFoundException;
import com.ecommerce.project.model.Cart;
import com.ecommerce.project.model.CartItem;
import com.ecommerce.project.model.User;
import com.ecommerce.project.payload.CartDTO;
import com.ecommerce.project.payload.CartItemDTO;
import com.ecommerce.project.repository.UserRepository;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class AuthUtil {
    @Autowired
    UserRepository userRepository;
    @Autowired
    ModelMapper modelMapper;

    public User getCurrentUser(){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String currUser = authentication.getName();
        User user = userRepository.findByUserName(currUser).orElseThrow(()-> new ApiException("userName not found"));
        return userRepository.findByUserName(user.getUserName()).orElseThrow(()->new ResourcesNotFoundException("username",user.getUserName(),"user"));
    }

    public String getCurrentUserName(){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication.getName();
    }

    public String getCurrentUserEmail(){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String currUser = authentication.getName();
        User user = userRepository.findByUserName(currUser).orElseThrow(()-> new ApiException("userName not found"));
        return user.getUserEmail();
    }

    public List<CartDTO> cartListToCartDTOList(List<Cart> carts){
        List<CartDTO> cartDTOS = new ArrayList<>();
        for (Cart cart : carts) {
            CartDTO cartDTO = modelMapper.map(cart, CartDTO.class);
            List<CartItemDTO> cartItemDTOS = new ArrayList<>();

            for(CartItem cartItem : cart.getCartItems()){
                cartDTO.setTotalPrice(cartDTO.getTotalPrice()+cartItem.getPrice());
                cartItemDTOS.add(modelMapper.map(cartItem, CartItemDTO.class));
            }
            cartDTO.setTotalPrice(cart.getTotalPrice());
            cartDTO.setCartItems(cartItemDTOS);
            cartDTOS.add(cartDTO);
        }
        return cartDTOS;

    }

    public CartDTO cartToCartDTO(Cart cart){
        List<CartItemDTO> cartItemDTOS = new ArrayList<>();
        CartDTO cartDTO = modelMapper.map(cart,CartDTO.class);
        for(CartItem cartItem : cart.getCartItems()){
            cartItemDTOS.add(modelMapper.map(cartItem, CartItemDTO.class));
        }
        cartDTO.setTotalPrice(cart.getTotalPrice());
        cartDTO.setCartItems(cartItemDTOS);
        return cartDTO;

    }

}
