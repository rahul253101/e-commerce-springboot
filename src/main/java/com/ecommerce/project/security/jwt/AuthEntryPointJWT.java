package com.ecommerce.project.security.jwt;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@Component
public class AuthEntryPointJWT implements AuthenticationEntryPoint {
    Logger logger = LoggerFactory.getLogger(AuthEntryPointJWT.class);
    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response, AuthenticationException authException) throws IOException, ServletException {

        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        logger.error("UNAUTHORIZED error: {}, for Path: {}",authException.getMessage(),request.getServletPath());
        Map<String,Object> map = new HashMap<>();
        map.put("Staus",HttpServletResponse.SC_UNAUTHORIZED);
        map.put("error","UNAUTHORIZED");
        map.put("Message",authException.getMessage());
        map.put("Path",request.getServletPath());

        ObjectMapper mapper = new ObjectMapper();
        mapper.writeValue(response.getOutputStream(),map);
    }
}
