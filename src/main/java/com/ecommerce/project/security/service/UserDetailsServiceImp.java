package com.ecommerce.project.security.service;

import com.ecommerce.project.model.User;
import com.ecommerce.project.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserDetailsServiceImp implements UserDetailsService {

    @Autowired
    UserRepository userRepository;

    @Override
    @Transactional
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
//        System.out.println("loadByUserName");
//        System.out.println(username);
//        System.out.println(userRepository.count());
//        try{
//            Boolean ans = userRepository.existsByUserName(username);
//            System.out.println(ans);
//            List<User> allUsers = userRepository.findAll();
//            System.out.println("All users in DB:");
//            allUsers.forEach(user -> System.out.println(" - " + user.getUserName() + " (password: " + user.getUserPassword()+")"));
//        } catch (Exception e) {
//            System.out.println(e.getMessage());
//        }


        User user = userRepository.findByUserName(username)
                .orElseThrow(()-> new UsernameNotFoundException(username));

//        System.out.println(user);
        return UserDetailsImp.build(user);
    }
}
