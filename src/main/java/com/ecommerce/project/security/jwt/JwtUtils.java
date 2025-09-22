package com.ecommerce.project.security.jwt;

import com.ecommerce.project.security.service.UserDetailsImp;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.UnsupportedJwtException;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseCookie;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import org.springframework.web.util.WebUtils;

import javax.crypto.SecretKey;
import java.security.Key;
import java.util.Date;


@Component
public class JwtUtils {
    @Value("${spring.app.jwtSecret}")
    String jwtSecret;
    @Value("${spring.app.jwtExpirationTimeInMs}")
    Long jwtExpirationTimeInMs;
    @Value("${spring.app.cookieName}")
    String cookieName;


    Logger logger =  LoggerFactory.getLogger(JwtUtils.class);

    //to get jwtTokens from header
    public String getJwtTokensFromHeader(HttpServletRequest request){

        String rawToken = request.getHeader("Authorization");
        logger.debug("Authorization Header {}", rawToken);
        System.out.println(rawToken);
        if(rawToken != null && rawToken.startsWith("Bearer ")){
            return rawToken.substring(7);
        }
        return null;
    }

    //to get token from cookie
    public String getJwtTokensFromCookie(HttpServletRequest request){
        Cookie cookie = WebUtils.getCookie(request,cookieName);
        if(cookie != null){
            return cookie.getValue();
        }else{
            return null;
        }
    }

    //to make a cookie
    public ResponseCookie generateJwtCookie(UserDetailsImp userDetailsImp){
        String token = generateJwtTokenFromUserName(userDetailsImp);
        return ResponseCookie.from(cookieName,token)
                .path("/api")
                .maxAge(24*60*60*30)
                .httpOnly(false)
                .build();
    }

    //to make a clean cookie
    public ResponseCookie generateCleanJwtCookie(){
        return ResponseCookie.from(cookieName,null)
                .path("/api")
                .build();
    }

    //to implement tokens
    public String generateJwtTokenFromUserName(UserDetails userDetails){
        return Jwts.builder().subject(userDetails.getUsername()).
                issuedAt(new Date()).
                expiration(new Date((new Date().getTime() + jwtExpirationTimeInMs))).
                signWith(key()).
                compact();
    }
    //to implement to get username from tokens
    public String getUserNameFromJwtToken(String token){
        return Jwts.parser().verifyWith((SecretKey) key()).
                build().
                parseSignedClaims(token).
                getPayload().
                getSubject();
    }
    //signature key

    public Key key(){

        return Keys.hmacShaKeyFor(
                Decoders.BASE64.decode(jwtSecret)
        );
    }
    //to validate tokens

    public Boolean validateJwtTokens(String token){
        try{
            Jwts.parser().verifyWith((SecretKey) key()).
                    build().
                    parseSignedClaims(token);
            return true;
        }catch (MalformedJwtException e){
            logger.error("Invalid jwt token: {}",e.getMessage());
        }catch (ExpiredJwtException e){
            logger.error("Expired jwt token: {}", e.getMessage());
        }catch (UnsupportedJwtException e){
            logger.error("Your jwt token is not supported: {}",e.getMessage());
        }catch (IllegalArgumentException e){
            logger.error("jwt token is empty: {}",e.getMessage());
        }

        return false;
    }
}
