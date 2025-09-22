package com.ecommerce.project.service;

import com.ecommerce.project.exception.ApiException;
import com.ecommerce.project.exception.ResourcesNotFoundException;
import com.ecommerce.project.model.Address;
import com.ecommerce.project.model.User;
import com.ecommerce.project.payload.AddressDTO;
import com.ecommerce.project.repository.AddressRepository;
import com.ecommerce.project.repository.UserRepository;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class AddressServiceImp implements AddressService{

    @Autowired
    AddressRepository addressRepository;
    @Autowired
    UserRepository userRepository;
    @Autowired
    ModelMapper modelMapper;


    @Override
    public Address createAddress(AddressDTO address, User currUser) {
        Address userAddress = modelMapper.map(address,Address.class);
        userAddress.setUser(currUser);
        currUser.getAddresses().add(userAddress);
        currUser.setAddresses(currUser.getAddresses());
        return addressRepository.save(userAddress);
    }

    @Override
    public List<Address> getAllAddress() {
        List<Address> addresses =  addressRepository.findAll();
        if(addresses.isEmpty()){
            throw new ResourcesNotFoundException("User","address","address");
        }
        return addresses;
    }

    @Override
    public Address getAddressByAddressId(Long addressId) {
        return addressRepository.findById(addressId).orElseThrow(
                ()->new ResourcesNotFoundException("addressId","Address",Long.toString(addressId)));
    }

    @Override
    public List<Address> getAddressByUser(User currUser) {
        List<Address> addresses = currUser.getAddresses();

        if(addresses.isEmpty()){
            throw new ResourcesNotFoundException("addressId","Address",Long.toString(currUser.getUserId()));
        }

        return addresses;
    }

    @Override
    public Address updateAddressByAddressId(Long addressId, AddressDTO addressDTO) {
        Address address = addressRepository.findById(addressId).orElseThrow(
                ()->new ResourcesNotFoundException("addressId","Address",Long.toString(addressId)));

        Address updatedAddress = modelMapper.map(addressDTO,Address.class);

//        address.setUser(null);
//        currUser.getAddresses().remove(address);
//        addressRepository.delete(address);
//        updatedAddress.setUser(currUser);
//        addressRepository.save(updatedAddress);

        if(updatedAddress.getStreet() != null){
            address.setStreet(updatedAddress.getStreet());
        }
        if(updatedAddress.getBuildingName()!=null){
            address.setBuildingName(updatedAddress.getBuildingName());
        }
        if(updatedAddress.getCity() != null){
            address.setCity(updatedAddress.getCity());
        }
        if(updatedAddress.getCountry() != null){
            address.setCountry(updatedAddress.getCountry());
        }
        if(updatedAddress.getPincode() != null){
            address.setPincode(updatedAddress.getPincode());
        }
        if(updatedAddress.getState() != null){
            address.setState(updatedAddress.getState());
        }

//        currUser.getAddresses().add(updatedAddress);

        return addressRepository.save(address);
    }

    @Override
    public Address deleteUserAddress(Long addressId, User currUser) {
        Address address = addressRepository.findById(addressId).orElseThrow(
                ()->new ResourcesNotFoundException("addressId","Address",Long.toString(addressId)));
        address.setUser(null);
        currUser.getAddresses().remove(address);
        addressRepository.delete(address);
        return address;
    }
}
