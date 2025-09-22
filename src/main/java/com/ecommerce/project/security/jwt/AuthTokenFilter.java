package com.ecommerce.project.security.jwt;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class AuthTokenFilter extends OncePerRequestFilter {
    @Autowired
    JwtUtils jwtUtils;
    @Autowired
    UserDetailsService userDetailsService;
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        Logger logger = LoggerFactory.getLogger(AuthTokenFilter.class);

        try{
            logger.debug("AuthTokenFilter is called for URI: {}",request.getRequestURL());

            // if you use Jwt token for Authentication:
            //String token = jwtUtils.getJwtTokensFromHeader(request);

            // if you use Jwt cookie for Authentication:
            String token = jwtUtils.getJwtTokensFromCookie(request);

            // if you use bearer token for Authentication:
            if(token == null){
                token = jwtUtils.getJwtTokensFromHeader(request);
            }

            if(token != null && jwtUtils.validateJwtTokens(token)){
                String userName = jwtUtils.getUserNameFromJwtToken(token);
                UserDetails userDetails = userDetailsService.loadUserByUsername(userName);
                UsernamePasswordAuthenticationToken usernamePasswordAuthenticationToken = new UsernamePasswordAuthenticationToken(
                        userDetails, null, userDetails.getAuthorities()
                );
                usernamePasswordAuthenticationToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(usernamePasswordAuthenticationToken);
                logger.debug("Roles from JWT: {}",userDetails.getAuthorities());
            }
        } catch (Exception e) {
            logger.error("Can not set user authentication: {}",e.getMessage());
//            throw new RuntimeException(e);
        }

        filterChain.doFilter(request, response);

    }
}
