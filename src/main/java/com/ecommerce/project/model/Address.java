package com.ecommerce.project.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Address {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long addressId;
    @NotBlank
    @Size(min = 6, message = "minimum size required is 6")
    public String pincode;
    @NotBlank
    @Size(min = 7, message = "minimum size required is 7")
    public String street;
    @NotBlank
    @Size(min = 2, max = 2, message = "minimum size required is 2")
    public String state;
    @NotBlank
    @Size(min = 5, max = 10, message = "minimum size required is 5 and maximum 10")
    public String city;
    @NotBlank
    @Size(min = 5, max = 15, message = "minimum size required is 5 and maximum 15")
    public String buildingName;
    @NotBlank
    @Size(min = 2, max = 2, message = "minimum size required is 2")
    public String country;
    @ManyToOne(cascade = {CascadeType.ALL})
    @JsonIgnore
    public User user;
}
