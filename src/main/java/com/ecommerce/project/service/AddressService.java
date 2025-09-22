package com.ecommerce.project.service;

import com.ecommerce.project.model.Address;
import com.ecommerce.project.model.User;
import com.ecommerce.project.payload.AddressDTO;
import jakarta.validation.Valid;

import java.util.List;

public interface AddressService {
    Address createAddress(@Valid AddressDTO address, User currUser);

    List<Address> getAllAddress();

    Address getAddressByAddressId(Long addressId);

    List<Address> getAddressByUser(User currUser);

    Address updateAddressByAddressId(Long addressId, @Valid AddressDTO addressDTO);

    Address deleteUserAddress(Long addressId, User currUser);
}
