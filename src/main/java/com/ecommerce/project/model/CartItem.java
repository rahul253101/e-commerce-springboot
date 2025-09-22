package com.ecommerce.project.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.ToString;

import java.util.List;


@Entity
public class CartItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long cartItemId;

    @ManyToOne()
    @JoinColumn(name = "cart_id")
    @JsonIgnore
    Cart cart;

    Double discount;
    Double price;
    Integer quantity;
    @ManyToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "product_id")
    Products product;

    public CartItem(Long cartItemId, Cart cart, Double discount, Double price, Integer quantity, Products product) {
        this.cartItemId = cartItemId;
        this.cart = cart;
        this.discount = discount;
        this.price = price;
        this.quantity = quantity;
        this.product = product;
    }

    public CartItem() {
    }

    public Long getCartItemId() {
        return cartItemId;
    }

    public void setCartItemId(Long cartItemId) {
        this.cartItemId = cartItemId;
    }

    public Products getProduct() {
        return product;
    }

    public void setProduct(Products product) {
        this.product = product;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public Double getPrice() {
        return price;
    }

    public void setPrice(Double price) {
        this.price = price;
    }

    public Double getDiscount() {
        return discount;
    }

    public void setDiscount(Double discount) {
        this.discount = discount;
    }

    public Cart getCart() {
        return cart;
    }

    public void setCart(Cart cart) {
        this.cart = cart;
    }

    @Override
    public String toString() {
        return "CartItem{" +
                "discount=" + discount +
                ", price=" + price +
                ", quantity=" + quantity +
                ", cartItemId=" + cartItemId +
                '}';
    }
}
