package com.ecommerce.project.payload;

import com.ecommerce.project.model.Payment;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;


@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderResponse {
    Long orderId;
    List<OrderItemResponse> orderItems;
    LocalDate localDate;
    Double totalAmount;
    Payment payment;
    Long addressId;
    String orderStatus;
    String email;
}
