package com.ecommerce.project.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Products {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long productId;
    @NotBlank
    @Size(min=3, message = "The value must least contain 3 characters!!")
    String productName;
    @Size(min=5, message = "The value must least contain 5 characters!!")
    String productDescription;
    String productImage;
    @NotNull
    Double productPrice;
    Double productSpecialPrice;
    @NotNull
    Double productDiscount;
    @NotNull
    Long productQuantity;

    @ManyToOne
    @JoinColumn(name="productCategoryId")
    Categories productCategory;

    @ManyToOne
    User seller;
    @OneToMany(mappedBy = "product",cascade = CascadeType.ALL, orphanRemoval = true)
    List<CartItem> cartItems = new ArrayList<>();

    public void setProductSpecialPrice(Double productPrice, Double productDiscount) {
        this.productSpecialPrice = productPrice - (productDiscount * (0.01) * productPrice);
    }

    @Override
    public String toString() {
        return "Products{" +
                "productId=" + productId +
                ", productName='" + productName + '\'' +
                ", productDescription='" + productDescription + '\'' +
                ", productImage='" + productImage + '\'' +
                ", productPrice=" + productPrice +
                ", productSpecialPrice=" + productSpecialPrice +
                ", productDiscount=" + productDiscount +
                ", productQuantity=" + productQuantity +
                ", productCategory=" + productCategory +
                ", seller=" + seller +
                ", cartItems=" + cartItems +
                '}';
    }
}
