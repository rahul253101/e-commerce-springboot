package com.ecommerce.project.service;

import com.ecommerce.project.payload.OrderDTO;
import com.ecommerce.project.payload.OrderResponse;

public interface OrderService {

    OrderResponse addProducts(String paymentMethod, OrderDTO orderDTO);
}
