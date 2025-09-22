package com.ecommerce.project.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI customOpenApi(){

        // security-schema
        SecurityScheme securityScheme = new SecurityScheme()
                .type(SecurityScheme.Type.HTTP)
                .scheme("bearer")
                .bearerFormat("JWT");

        // component
        Components components = new Components().addSecuritySchemes("BearerToken",securityScheme);

        // security requirement
        SecurityRequirement securityRequirement = new SecurityRequirement().addList("BearerToken");

        // return obj
        return new OpenAPI()
                .info(new Info()
                        .title("SpringBoot Ecommerce-app")
                        .description("This is simple ecommerce backend")
                        .summary("This application is hosted on Aws cloud using elastic beanstalk and RDS")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Rahul S")
                                .email("Rahul.S@ltimindtree.com")
                                .url("https://github.com/rahul253101/e-commerce-springboot")
                                ))
                .components(components)
                .addSecurityItem(securityRequirement);

    }



}
