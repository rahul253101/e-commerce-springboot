package com.ecommerce.project.controller;

import com.ecommerce.project.exception.ResourcesNotFoundException;
import com.ecommerce.project.model.*;
import com.ecommerce.project.payload.OrderDTO;
import com.ecommerce.project.payload.OrderItemResponse;
import com.ecommerce.project.payload.OrderResponse;
import com.ecommerce.project.repository.*;
import com.ecommerce.project.service.ProductService;
import com.ecommerce.project.util.AuthUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api")
public class OrderController {
    @Autowired
    AuthUtil authUtil;
    @Autowired
    CartRepository cartRepository;
    @Autowired
    AddressRepository addressRepository;
    @Autowired
    PaymentRepository paymentRepository;
    @Autowired
    OrderRepository orderRepository;
    @Autowired
    OrderItemRepository orderItemRepository;
    @Autowired
    ProductRepository productRepository;
    @Autowired
    ModelMapper modelMapper;
    @Autowired
    ProductService productService;
    @Autowired
    UserRepository userRepository;


    @Operation(summary = "This endpoint is used to checkout the cart")
    @ApiResponse(responseCode = "302", description = "If the address is found")
    @ApiResponse(responseCode = "500", description = "Internal Server Error")
    @ApiResponse(responseCode = "400", description = "Bad request check your inputs")
    @ApiResponse(responseCode = "403", description = "You are not authorized")
    @ApiResponse(responseCode = "401", description = "You are not authenticated")
    @ApiResponse(responseCode = "404", description = "resource not found")

    @Transactional
    @PostMapping("/order/users/payments/{paymentMethod}")
    public ResponseEntity<?> addProducts(@PathVariable String paymentMethod, @RequestBody OrderDTO orderDTO){

        String userEmail = authUtil.getCurrentUserEmail();
        Cart userCart = cartRepository.findCartByUserEmail(userEmail);

        if(userCart == null || userCart.getCartItems().isEmpty()){
            throw new ResourcesNotFoundException("Cart","cart",userEmail);
        }

        Address userAddress = addressRepository.findById(orderDTO.getAddressId()).orElseThrow(()->
                new ResourcesNotFoundException("Address","address",Long.toString(orderDTO.getAddressId())));



        //payment
        Payment userPayment = new Payment();
        userPayment.setPaymentMethod(orderDTO.getPaymentMethod());
        userPayment.setPgName(orderDTO.getPgName());
        userPayment.setPgPaymentId(orderDTO.getPgPaymentId());
        userPayment.setPgResponseMessage(orderDTO.getPgResponseMessage());
        userPayment.setPgStatus(orderDTO.getPgStatus());
        userPayment.setPaymentMethod(paymentMethod);


        //order
        Order userOrder = new Order();
        userOrder.setAddress(userAddress);
        userOrder.setEmail(userEmail);
        userOrder.setTotalAmount(userCart.getTotalPrice());
        userOrder.setOrderStatus("Order successful!!!");
        userOrder.setLocalDate(LocalDate.now());
        List<OrderItem> orderItemList = new ArrayList<>();

        userCart.getCartItems().forEach(cartItem -> {
            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(userOrder);
            orderItem.setDiscount(cartItem.getDiscount());
            orderItem.setQuantity(cartItem.getQuantity());
            orderItem.setPrice(cartItem.getPrice());
            orderItem.setProducts(cartItem.getProduct());
            orderItemRepository.save(orderItem);
            orderItemList.add(orderItem);
        });
        userOrder.setOrderItems(orderItemList);


        paymentRepository.save(userPayment);
        userOrder.setPayment(userPayment);

        orderRepository.save(userOrder);

        userPayment.setOrder(userOrder);
        paymentRepository.save(userPayment);


        //post process
        userCart.getCartItems().forEach(cartItem -> {
            Products product = cartItem.getProduct();
            product.setProductQuantity(product.getProductQuantity() - cartItem.getQuantity());

            if(product.getProductQuantity()>0){
                productRepository.save(product);
            }else{
                productService.deleteProduct(product.getProductId());
            }
            int x = cartRepository.deleteByCartIdAndProductId(cartItem.getCart().getCartId(),cartItem.getProduct().getProductId());
            System.out.println(x);
        });

        //clear cart
        cartRepository.deleteCart(userCart.getCartId());

        OrderResponse orderResponse = modelMapper.map(userOrder, OrderResponse.class);
        List<OrderItemResponse> orderItemResponses = new ArrayList<>();
        userOrder.getOrderItems().forEach(orderItem -> {
            orderItemResponses.add(modelMapper.map(orderItem, OrderItemResponse.class));
        });

        orderResponse.setOrderItems(orderItemResponses);

        return new ResponseEntity<>(orderResponse, HttpStatus.CREATED);

    }
}
