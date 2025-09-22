package com.ecommerce.project.payload;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PaymentResponse {
    Long paymentId;
    String paymentMethod;
    String pgName;
    String pgPaymentId;
    String pgResponseMessage;
    String pgStatus;
}
