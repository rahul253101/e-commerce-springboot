package com.ecommerce.project.payload;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor

public class AddressResponse {
    public Long pincode;
    public String street;
    public String state;
    public String city;
    public String buildingName;
    public String country;
}
