package com.ecommerce.project.security.webConfig;

import com.ecommerce.project.model.AppRoles;
import com.ecommerce.project.model.Role;
import com.ecommerce.project.model.User;
import com.ecommerce.project.repository.RoleRepository;
import com.ecommerce.project.repository.UserRepository;
import com.ecommerce.project.security.jwt.AuthEntryPointJWT;
import com.ecommerce.project.security.jwt.AuthTokenFilter;
import com.ecommerce.project.security.service.UserDetailsServiceImp;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.orm.hibernate5.SpringBeanContainer;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityCustomizer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import java.util.Set;


@Configuration
@EnableWebSecurity
public class WebSecurityConfig {

    @Autowired
    AuthEntryPointJWT authEntryPointJWT;
    @Autowired
    UserDetailsServiceImp userDetailsService;
    @Autowired
    UserRepository userRepository;
    @Autowired
    RoleRepository roleRepository;

    @Autowired
    ApplicationContext applicationContext;

    @Bean
    public AuthTokenFilter authTokenFilter(){
        return new AuthTokenFilter();
    }

    @Bean
    public PasswordEncoder passwordEncoder(){
        return new BCryptPasswordEncoder();
    }


    @Bean
    public DaoAuthenticationProvider authenticationProvider(){
        DaoAuthenticationProvider authenticationProvider = new DaoAuthenticationProvider();
        authenticationProvider.setPasswordEncoder(passwordEncoder());
        authenticationProvider.setUserDetailsService(userDetailsService);
        return authenticationProvider;
    }

    @Bean
    SecurityFilterChain defaultSecurityFilterChain(HttpSecurity http) throws Exception {

        http.authorizeHttpRequests(request-> request.requestMatchers("/api/auth/**").permitAll()
               .requestMatchers("/api/admin").permitAll()
               .requestMatchers("/v3/api-docs/**").permitAll()
               .requestMatchers("/swagger-ui/**").permitAll()
               .requestMatchers("/api/test/**").permitAll()
               .requestMatchers("/images/**").permitAll()
               .requestMatchers("/h2-console/**").permitAll()
               .anyRequest().authenticated())
               .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS));
        http.authenticationProvider(authenticationProvider());
        //http.formLogin(Customizer.withDefaults());
        //http.httpBasic(Customizer.withDefaults());
        http.csrf(
                csrf->csrf.disable());

        http.headers(header->header.frameOptions(
                frameOptions-> frameOptions.sameOrigin()));
        http.exceptionHandling(exception->exception.authenticationEntryPoint(authEntryPointJWT));
        http.addFilterBefore(authTokenFilter(), UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();

    }
    @Bean
    public WebSecurityCustomizer webSecurityCustomizer(){
        return web -> web.ignoring().requestMatchers("/v2/api-docs", "/configuration/ui",
                "/swagger-ui.html",
                "/configuration/security",
                "/webjars/**",
                "/swagger-resources/**",
                "/configuration/ui");
    }



    @Bean

    //TYPE1
    // this is constructor injection as RoleRepository and UserRepository are beans created automatially by spring
    // so constructor injection is done automatically as the name and type of the beans are same as that of the
    // parameter name and type.

    // here autowire are avoided(setter injection is avoided)
    // public CommandLineRunner init(UserRepository userRepository, RoleRepository roleRepository) (construction injection is used)

    //TYPE2

    // public CommandLineRunner init() in this type insted of passing the values we just autowire the variables in
    // class level
    //@Autowired
    //UserRepository userRepository;
    //@Autowired
    //RoleRepository roleRepository;
    //@Autowired
    //AuthTokenFilter authTokenFilter;

    // and these are used inside the code

    public CommandLineRunner init(){
        return args -> {

//            RoleRepository roleRepository1 = applicationContext.getBean(RoleRepository.class);

            Role adminRole = roleRepository.findByRoleName(AppRoles.ROLE_ADMIN).orElseGet( ()->{
                Role role1 = new Role(AppRoles.ROLE_ADMIN);
                return roleRepository.save(role1);
                }
            );

            Role sellerRole = roleRepository.findByRoleName(AppRoles.ROLE_SELLER).orElseGet( ()->{
                    Role role2 = new Role(AppRoles.ROLE_SELLER);
                    return roleRepository.save(role2);
                }
            );

            Role userRole = roleRepository.findByRoleName(AppRoles.ROLE_USER).orElseGet(()->{
                Role role3 = new Role(AppRoles.ROLE_USER);
                return roleRepository.save(role3);
            });

            Set<Role> sellerRoles = Set.of(sellerRole);
            Set<Role> adminRoles = Set.of(adminRole);
            Set<Role> userRoles = Set.of(userRole);


            if(!userRepository.existsByUserEmail("admin@gmail.com") && !userRepository.existsByUserName("admin")){
                User admin = new User("admin","admin@gmail.com",passwordEncoder().encode("adminPassword"));
                userRepository.save(admin);


            }

            if(!userRepository.existsByUserEmail("seller1@gmail.com") && !userRepository.existsByUserName("seller1")){
                User seller1 = new User("seller1","seller1@gmail.com",passwordEncoder().encode("seller1Password"));
                userRepository.save(seller1);

            }


            if(!userRepository.existsByUserEmail("user1@gmail.com") && !userRepository.existsByUserName("user1")){
                User user1 = new User("user1","user1@gmail.com",passwordEncoder().encode("user1Password"));
                userRepository.save(user1);

            }

            // Update roles for existing users
            userRepository.findByUserName("user1").ifPresent(user -> {
                user.setRoles(userRoles);
                userRepository.save(user);
            });

            userRepository.findByUserName("seller1").ifPresent(seller -> {
                seller.setRoles(sellerRoles);
                userRepository.save(seller);
            });

            userRepository.findByUserName("admin").ifPresent(admin -> {
                admin.setRoles(adminRoles);
                userRepository.save(admin);
            });


        };

    }



}
