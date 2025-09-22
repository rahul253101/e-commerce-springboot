package com.ecommerce.project.controller;
import com.ecommerce.project.model.Cart;
import com.ecommerce.project.model.User;
import com.ecommerce.project.payload.CartDTO;
import com.ecommerce.project.payload.CartItemDTO;
import com.ecommerce.project.repository.CartItemRepository;
import com.ecommerce.project.repository.CartRepository;
import com.ecommerce.project.repository.ProductRepository;
import com.ecommerce.project.service.CartItemService;
import com.ecommerce.project.service.CartService;
import com.ecommerce.project.util.AuthUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;


import java.util.List;
import java.util.stream.Stream;

@RestController
@RequestMapping("/api/")
public class CartController {
    @Autowired
    CartService cartService;
    @Autowired
    ModelMapper modelMapper;
    @Autowired
    AuthUtil authUtil;
    @Autowired
    CartItemService cartItemService;

    @Operation(summary = "This endpoint is used to add cart")
    @ApiResponse(responseCode = "302", description = "If the address is found")
    @ApiResponse(responseCode = "500", description = "Internal Server Error")
    @ApiResponse(responseCode = "400", description = "Bad request check your inputs")
    @ApiResponse(responseCode = "403", description = "You are not authorized")
    @ApiResponse(responseCode = "401", description = "You are not authenticated")
    @ApiResponse(responseCode = "404", description = "resource not found")

    @PostMapping("carts/products/{productId}/quantity/{quantity}")
    public ResponseEntity<?> addProductToCart(@PathVariable Long productId, @PathVariable Integer quantity){
        User user = authUtil.getCurrentUser();
        Cart myCart = cartService.addProductToCart(productId,quantity);

        Stream<CartItemDTO> cartItemDTO = myCart
                .getCartItems()
                .stream()
                .map(items->modelMapper.map(items,CartItemDTO.class));

        CartDTO cartDTO = new CartDTO();
        cartDTO.setTotalPrice(myCart.getTotalPrice());
        cartDTO.setCartId(myCart.getCartId());
        cartDTO.setCartItems(cartItemDTO.toList());
        cartDTO.setUser(user);
        return new ResponseEntity<>(cartDTO, HttpStatus.OK);
    }


    @Operation(summary = "This endpoint is used to get all the carts")
    @ApiResponse(responseCode = "302", description = "If the address is found")
    @ApiResponse(responseCode = "500", description = "Internal Server Error")
    @ApiResponse(responseCode = "400", description = "Bad request check your inputs")
    @ApiResponse(responseCode = "403", description = "You are not authorized")
    @ApiResponse(responseCode = "401", description = "You are not authenticated")
    @ApiResponse(responseCode = "404", description = "resource not found")

    @GetMapping("carts")
    public ResponseEntity<List<CartDTO>> getAllCarts(){
        List<Cart> carts = cartService.getAllCarts();
        List<CartDTO> cartDTOS = authUtil.cartListToCartDTOList(carts);
        return new ResponseEntity<>(cartDTOS,HttpStatus.FOUND);
    }


    @Operation(summary = "This endpoint is used to get the current user cart")
    @ApiResponse(responseCode = "302", description = "If the address is found")
    @ApiResponse(responseCode = "500", description = "Internal Server Error")
    @ApiResponse(responseCode = "400", description = "Bad request check your inputs")
    @ApiResponse(responseCode = "403", description = "You are not authorized")
    @ApiResponse(responseCode = "401", description = "You are not authenticated")
    @ApiResponse(responseCode = "404", description = "resource not found")

    @GetMapping("carts/users/cart")
    public ResponseEntity<CartDTO> getUserCart(String emailId, Long cartId){
        Cart cart = cartService.getCartByUser(emailId, cartId);
        CartDTO cartDTO = authUtil.cartToCartDTO(cart);
        return new ResponseEntity<>(cartDTO,HttpStatus.FOUND);
    }

    @Operation(summary = "This endpoint is used to update current user cart")
    @ApiResponse(responseCode = "302", description = "If the address is found")
    @ApiResponse(responseCode = "500", description = "Internal Server Error")
    @ApiResponse(responseCode = "400", description = "Bad request check your inputs")
    @ApiResponse(responseCode = "403", description = "You are not authorized")
    @ApiResponse(responseCode = "401", description = "You are not authenticated")
    @ApiResponse(responseCode = "404", description = "resource not found")

    @PutMapping("cart/products/{productId}/quantity/{quantity}")
    public ResponseEntity<CartDTO> updateUserCart(@PathVariable Long productId, @PathVariable String quantity){
        int addOrDelete = 1;
        if(quantity.equalsIgnoreCase("delete")){
            addOrDelete = -1;
        }
        Cart myCart = cartItemService.updateUserCartItem(productId,addOrDelete);
        System.out.println(myCart.getTotalPrice());
        CartDTO cartDTO = authUtil.cartToCartDTO(myCart);
        cartDTO.setTotalPrice(myCart.getTotalPrice());
        return new ResponseEntity<>(cartDTO,HttpStatus.OK);

    }

    @Operation(summary = "This endpoint is used to delete the product in cart by productId and cartId")
    @ApiResponse(responseCode = "302", description = "If the address is found")
    @ApiResponse(responseCode = "500", description = "Internal Server Error")
    @ApiResponse(responseCode = "400", description = "Bad request check your inputs")
    @ApiResponse(responseCode = "403", description = "You are not authorized")
    @ApiResponse(responseCode = "401", description = "You are not authenticated")
    @ApiResponse(responseCode = "404", description = "resource not found")

    @Transactional
    @DeleteMapping("carts/{cartId}/product/{productId}")
    public ResponseEntity<String> deleteProductFromCart(@PathVariable Long cartId, @PathVariable Long productId){
        cartItemService.deleteCartItemFromCart(cartId,productId);
        return new ResponseEntity<>("Product is deleted",HttpStatus.OK);

    }

}
