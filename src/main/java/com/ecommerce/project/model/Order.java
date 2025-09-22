package com.ecommerce.project.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;

import java.time.LocalDate;
import java.util.List;
@Entity
@Table(name = "Orders")
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long orderId;

    @OneToMany(cascade = CascadeType.ALL,mappedBy = "order")
    List<OrderItem> orderItems;


    @Email
    String email;

    @JsonIgnore
    @OneToOne
    Payment payment;


    LocalDate localDate;
    Double totalAmount;
    String orderStatus;


    @ManyToOne
    @JoinColumn(name = "address_id")
    Address address;

    public Order() {
    }

    public Order(Long orderId, List<OrderItem> orderItems, String email,
                 Payment payment, LocalDate localDate, Double totalAmount,
                 String orderStatus, Address address) {
        this.orderId = orderId;
        this.orderItems = orderItems;
        this.email = email;
        this.payment = payment;
        this.localDate = localDate;
        this.totalAmount = totalAmount;
        this.orderStatus = orderStatus;
        this.address = address;
    }

    public Long getOrderId() {
        return orderId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    public List<OrderItem> getOrderItems() {
        return orderItems;
    }

    public void setOrderItems(List<OrderItem> orderItems) {
        this.orderItems = orderItems;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Payment getPayment() {
        return payment;
    }

    public void setPayment(Payment payment) {
        this.payment = payment;
    }

    public LocalDate getLocalDate() {
        return localDate;
    }

    public void setLocalDate(LocalDate localDate) {
        this.localDate = localDate;
    }

    public Double getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(Double totalAmount) {
        this.totalAmount = totalAmount;
    }

    public Address getAddress() {
        return address;
    }

    public void setAddress(Address address) {
        this.address = address;
    }

    public String getOrderStatus() {
        return orderStatus;
    }

    public void setOrderStatus(String orderStatus) {
        this.orderStatus = orderStatus;
    }
}

//@ManyToOne
//in the one side we write mappedby;
//the relationship is stored in opp class in which we have mention mappedby;