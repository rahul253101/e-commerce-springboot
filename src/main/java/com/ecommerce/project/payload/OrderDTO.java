package com.ecommerce.project.payload;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderDTO {
    Long orderId;
    String paymentMethod;
    String pgPaymentId;
    String pgStatus;
    String pgName;
    String pgResponseMessage;
    Long addressId;
}
