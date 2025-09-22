package com.ecommerce.project.controller;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.springframework.http.HttpHeaders;
import com.ecommerce.project.model.AppRoles;
import com.ecommerce.project.model.Role;
import com.ecommerce.project.model.User;
import com.ecommerce.project.repository.RoleRepository;
import com.ecommerce.project.repository.UserRepository;
import com.ecommerce.project.security.request.LoginRequest;
import com.ecommerce.project.security.request.SignUpRequest;
import com.ecommerce.project.security.response.LoginResponse;
import com.ecommerce.project.security.jwt.JwtUtils;
import com.ecommerce.project.security.response.MessageResponse;
import com.ecommerce.project.security.service.UserDetailsImp;
import com.ecommerce.project.security.service.UserDetailsServiceImp;
import jakarta.servlet.http.Cookie;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RequestMapping("/api/")
@RestController
public class AuthController {

    @Autowired
    JwtUtils jwtUtils;
    @Autowired
    UserDetailsServiceImp userDetailsService;
    @Autowired
    AuthenticationManager authenticationManager;
    @Autowired
    UserRepository userRepository;
    @Autowired
    PasswordEncoder passwordEncoder;
    @Autowired
    RoleRepository roleRepository;


    @PostMapping("auth/signIn")
    public ResponseEntity<?> signIn(@Valid @RequestBody LoginRequest loginRequest){
         Authentication authentication;
        try{

//            Debugging Code:
//            System.out.println(
//                    loginRequest.getUserName()
//            );
//
//            System.out.println(
//                    loginRequest.getUserPassword()
//            );

//            User user = userRepository.findByUserName("admin").orElseThrow(()->new RuntimeException("ee"));
//
//            if(passwordEncoder.matches(loginRequest.getUserPassword(),user.getUserPassword() )){
//                System.out.println(loginRequest.getUserPassword());
//                System.out.println(user.getUserPassword());
//                System.out.println("Password-Matches");
//            }else {
//                System.out.println("Password-Does'nt-Matches");
//            }
            authentication = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(loginRequest.getUserName(), loginRequest.getUserPassword()));


        } catch (AuthenticationException e) {
            Map<String, Object> map = new HashMap<>();
            map.put("message", "Bad credentials");
            map.put("status", false);
            return new ResponseEntity<Object>(map, HttpStatus.NOT_FOUND);
        }

        //setting security context:
        SecurityContextHolder.getContext().setAuthentication(authentication);
//        System.out.println("==============================================================================");
//        System.out.println(authentication);

        //getting userDetails:
        UserDetailsImp userDetails = (UserDetailsImp) authentication.getPrincipal();

        //generating token:
        String token = jwtUtils.generateJwtTokenFromUserName(userDetails);

        //generating cookie:
        ResponseCookie cookie = jwtUtils.generateJwtCookie(userDetails);

        //setting response obj:
        LoginResponse loginResponse = new LoginResponse();
        loginResponse.setJwtToken(token);
        loginResponse.setUserName(userDetails.getUsername());
        List<String> authorities = userDetails.getAuthorities().stream().map(authority->authority.getAuthority()).toList();
        loginResponse.setRoles(authorities);
        loginResponse.setUserId(userDetails.getId());


        //this is used if you use Jwt token for Authentication:

        //return new ResponseEntity<>(loginResponse, HttpStatus.OK);


        //this is used if you use Jwt cookie for Authentication:

        return ResponseEntity
                .ok()
                .header(HttpHeaders.SET_COOKIE,cookie.toString())
                .body(loginResponse);

    }
    @PostMapping("auth/signUp")
    public ResponseEntity<?> signUp(@Valid @RequestBody SignUpRequest signUpRequest){
        System.out.println("in");
        // check username is taken
        if(userRepository.existsByUserName(signUpRequest.getUserName())){
            return new ResponseEntity<>(new MessageResponse("username already taken!!"),HttpStatus.BAD_REQUEST);
        }

        // check email is taken
        if(userRepository.existsByUserEmail(signUpRequest.getUserEmail())){
            return new ResponseEntity<>(new MessageResponse("userEmail already taken!!"),HttpStatus.BAD_REQUEST);
        }

        Set<String> givenRoles = signUpRequest.getUserRoles();
        Set<Role> roles = new HashSet<>();


        if(givenRoles == null){
            roles.add(new Role(AppRoles.ROLE_USER));
        }else{
            for(String role: givenRoles){
                if(role.equals("Admin")){
                    roleRepository.findByRoleName(AppRoles.ROLE_ADMIN).orElseThrow(()->new RuntimeException("role not found"));
                    roles.add(new Role(AppRoles.ROLE_ADMIN));
                }else if (role.equals("Seller")) {
                    roleRepository.findByRoleName(AppRoles.ROLE_SELLER).orElseThrow(()->new RuntimeException("role not found"));
                    roles.add(new Role(AppRoles.ROLE_SELLER));
                }else{
                    roles.add(new Role(AppRoles.ROLE_USER));
                }
            }
        }

        User user = new User();
        user.setUserName(signUpRequest.getUserName());
        user.setUserEmail(signUpRequest.getUserEmail());
        user.setUserPassword(passwordEncoder.encode(signUpRequest.getUserPassword()));
        user.setRoles(roles);

        userRepository.save(user);

        return new ResponseEntity<>(new MessageResponse("user is created!"),HttpStatus.CREATED);
    }

    @Operation(summary = "This endpoint is used to get the username of the current user")
    @ApiResponse(responseCode = "302", description = "If the address is found")
    @ApiResponse(responseCode = "500", description = "Internal Server Error")
    @ApiResponse(responseCode = "400", description = "Bad request check your inputs")
    @ApiResponse(responseCode = "403", description = "You are not authorized")
    @ApiResponse(responseCode = "401", description = "You are not authenticated")
    @ApiResponse(responseCode = "404", description = "resource not found")
    @GetMapping("auth/userName")
    public ResponseEntity<String> getCurrentUserName(Authentication authentication){
        String name = authentication.getName();

        if(name != null){
            return  new ResponseEntity<>(name,HttpStatus.OK);
        }else{
            return new ResponseEntity<>("NULL",HttpStatus.BAD_REQUEST);
        }
    }
    @Operation(summary = "This endpoint is used to get the user-details of current user")
    @ApiResponse(responseCode = "302", description = "If the address is found")
    @ApiResponse(responseCode = "500", description = "Internal Server Error")
    @ApiResponse(responseCode = "400", description = "Bad request check your inputs")
    @ApiResponse(responseCode = "403", description = "You are not authorized")
    @ApiResponse(responseCode = "401", description = "You are not authenticated")
    @ApiResponse(responseCode = "404", description = "resource not found")
    @GetMapping("auth/userDetails")
    public ResponseEntity<LoginResponse> getCurrentUserDetails(Authentication authentication){
        UserDetailsImp userDetails = (UserDetailsImp) authentication.getPrincipal();

        LoginResponse loginResponse = new LoginResponse(userDetails.getId(),userDetails.getUsername(),null,userDetails.getAuthorities().stream().map(authority->authority.getAuthority()).toList());

        return new ResponseEntity<>(loginResponse, HttpStatus.OK);
    }
    @PostMapping("auth/signOut")
    public ResponseEntity<?> logOut(){
        ResponseCookie responseCookie = jwtUtils.generateCleanJwtCookie();
        return ResponseEntity
                .ok()
                .header(HttpHeaders.SET_COOKIE,responseCookie.toString())
                .body(new MessageResponse("You have been Signed Out!!"));
    }

}
