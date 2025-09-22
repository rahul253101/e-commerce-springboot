package com.ecommerce.project.controller;
import com.ecommerce.project.model.Address;
import com.ecommerce.project.model.User;
import com.ecommerce.project.payload.AddressDTO;
import com.ecommerce.project.payload.AddressResponse;
import com.ecommerce.project.service.AddressService;
import com.ecommerce.project.util.AuthUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class AddressController {

    @Autowired
    ModelMapper modelMapper;
    @Autowired
    AuthUtil authUtil;
    @Autowired
    AddressService addressService;

    @Operation(summary = "This endpoint is used to add a Address")
    @ApiResponse(responseCode = "201", description = "If the address is added successfully")
    @ApiResponse(responseCode = "500", description = "Internal Server Error")
    @ApiResponse(responseCode = "400", description = "Bad request check your inputs")
    @ApiResponse(responseCode = "403", description = "You are not authorized")
    @ApiResponse(responseCode = "401", description = "You are not authenticated")
    @PostMapping("/addresses")
    public ResponseEntity<?> addUserAddress(@Valid @RequestBody AddressDTO address){
        User currUser = authUtil.getCurrentUser();
        Address userAddress = addressService.createAddress(address,currUser);
        return new ResponseEntity<>(modelMapper.map(userAddress, AddressResponse.class), HttpStatus.CREATED);
    }
    @Operation(summary = "This endpoint is used to get all addresses")
    @ApiResponse(responseCode = "302", description = "If addresses are found")
    @ApiResponse(responseCode = "500", description = "Internal Server Error")
    @ApiResponse(responseCode = "400", description = "Bad request check your inputs")
    @ApiResponse(responseCode = "403", description = "You are not authorized")
    @ApiResponse(responseCode = "401", description = "You are not authenticated")
    @ApiResponse(responseCode = "404", description = "resource not found")
    @GetMapping("/addresses")
    public ResponseEntity<?> getAllAddress(){
        List<Address> addresses = addressService.getAllAddress();
        return new ResponseEntity<>(addresses,HttpStatus.FOUND);
    }

    @Operation(summary = "This endpoint is used to get address by addressId")
    @ApiResponse(responseCode = "302", description = "If the address is found")
    @ApiResponse(responseCode = "500", description = "Internal Server Error")
    @ApiResponse(responseCode = "400", description = "Bad request check your inputs")
    @ApiResponse(responseCode = "403", description = "You are not authorized")
    @ApiResponse(responseCode = "401", description = "You are not authenticated")
    @ApiResponse(responseCode = "404", description = "resource not found")
    @GetMapping("/addresses/{addressId}")
    public ResponseEntity<?> getAddressByAddressId(@PathVariable Long addressId){
        Address address = addressService.getAddressByAddressId(addressId);
        return new ResponseEntity<>(address,HttpStatus.FOUND);
    }

    @Operation(summary = "This endpoint is used to get the current user address")
    @ApiResponse(responseCode = "302", description = "If the address is found")
    @ApiResponse(responseCode = "500", description = "Internal Server Error")
    @ApiResponse(responseCode = "400", description = "Bad request check your inputs")
    @ApiResponse(responseCode = "403", description = "You are not authorized")
    @ApiResponse(responseCode = "401", description = "You are not authenticated")
    @ApiResponse(responseCode = "404", description = "resource not found")
    @GetMapping("/users/addresses")
    public ResponseEntity<?> getAddressByUser(){
        User currUser = authUtil.getCurrentUser();
        List<Address> addresses = addressService.getAddressByUser(currUser);
        return new ResponseEntity<>(addresses,HttpStatus.FOUND);
    }

    @Operation(summary = "This endpoint is used to update the existing address by addressId")
    @ApiResponse(responseCode = "201", description = "If the address is added successfully")
    @ApiResponse(responseCode = "500", description = "Internal Server Error")
    @ApiResponse(responseCode = "400", description = "Bad request check your inputs")
    @ApiResponse(responseCode = "403", description = "You are not authorized")
    @ApiResponse(responseCode = "401", description = "You are not authenticated")
    @ApiResponse(responseCode = "404", description = "resource not found")
    @PutMapping("/addresses/{addressId}")
    public ResponseEntity<?> updateAddressByAddressId(@PathVariable Long addressId, @Valid @RequestBody AddressDTO addressDTO){
//        User currUser = authUtil.getCurrentUser();
        Address updatedAddress = addressService.updateAddressByAddressId(addressId,addressDTO);
        return new ResponseEntity<>(modelMapper.map(updatedAddress,AddressDTO.class),HttpStatus.CREATED);
    }

    @Operation(summary = "This endpoint is used to delete the existing address by addressId")
    @ApiResponse(responseCode = "201", description = "If the address is added successfully")
    @ApiResponse(responseCode = "500", description = "Internal Server Error")
    @ApiResponse(responseCode = "400", description = "Bad request check your inputs")
    @ApiResponse(responseCode = "403", description = "You are not authorized")
    @ApiResponse(responseCode = "401", description = "You are not authenticated")
    @DeleteMapping("/addresses/{addressId}")
    public ResponseEntity<?> deleteUserAddress(@PathVariable Long addressId){
        User currUser = authUtil.getCurrentUser();
        Address address =  addressService.deleteUserAddress(addressId, currUser);
        return new ResponseEntity<>(modelMapper.map(address,AddressDTO.class),HttpStatus.OK);
    }

}
