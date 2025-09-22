package com.ecommerce.project.controller;

import com.ecommerce.project.exception.ResourcesNotFoundException;
import com.ecommerce.project.model.*;
import com.ecommerce.project.payload.OrderDTO;
import com.ecommerce.project.payload.OrderItemResponse;
import com.ecommerce.project.payload.OrderResponse;
import com.ecommerce.project.repository.*;
import com.ecommerce.project.service.OrderService;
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
    OrderService orderService;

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

        OrderResponse orderResponse = orderService.addProducts(paymentMethod, orderDTO);

        return new ResponseEntity<>(orderResponse, HttpStatus.CREATED);

    }
}
