package com.ecommerce.project.payload;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderItemResponse {
    Long orderItemId;
    ProductDTO products;
    Double discount;
    Double price;
    Long quantity;
}
