package com.main.sb_refe.security.jwt;

import com.main.sb_refe.security.services.UserDetailsImpl;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.UnsupportedJwtException;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;
import org.springframework.web.util.WebUtils;

import javax.crypto.SecretKey;
import java.security.Key;
import java.util.Date;

import static io.jsonwebtoken.Jwts.builder;
import static io.jsonwebtoken.Jwts.parser;


@Component
@Slf4j
public class JwtUtil {

    @Value("${spring.app.jwtExpirationMs}")
    private int jwtExpirationMs;

    @Value("${spring.app.jwtSecret}")
    private String jwtSecret;

    @Value("${spring.app.jwtCookies}")
    private String  jwtCookie;


//    public String getJwtFromHeader(HttpServletRequest request){
//        String bearerToken=request.getHeader("Authorization");
//        log.debug("authorization header ",bearerToken);
//        if(bearerToken!=null && bearerToken.startsWith("Bearer ")){
//            return bearerToken.substring(7);
//        }
//        return null;
//    }


    public String getJwtFromCookies(HttpServletRequest request){

        Cookie cookie= WebUtils.getCookie(request,jwtCookie);
        log.info("cookies received: {}", cookie);
        if(cookie!=null ){
            return cookie.getValue();
        }else{
            return null;
        }
    }

        public ResponseCookie generateJwtCookie(UserDetailsImpl userDetails){
            String jwt=generateTokenFromUserName(userDetails.getUsername());
            ResponseCookie responseCookie=ResponseCookie.from(jwtCookie,jwt)
                    .path("/api")
                    .maxAge(24*60*60)
                    .httpOnly(false)
                    .secure(false)
                    .build();
            return responseCookie;

        }

    public ResponseCookie getCleanCookie(){
        ResponseCookie responseCookie=ResponseCookie.from(jwtCookie,null)
                .path("/api")
                .build();
        return responseCookie;

    }
    //get token
    public  String generateTokenFromUserName(String userName){

        return builder()
                .subject(userName)
                .issuedAt(new Date())
                .expiration(new Date((new Date().getTime()+jwtExpirationMs)))
                .signWith(key())
                .compact();
    }

    //getting username from jwt token
    public String getUserNameFromJWTToken(String token){
        return parser()
                .verifyWith((SecretKey) key())
                .build().parseClaimsJws(token)
                .getPayload().getSubject();
    }

    //generate signing key
    public Key key(){
        return Keys.hmacShaKeyFor(
                Decoders.BASE64.decode(jwtSecret)
        );
    }

    public boolean validateJwtToken(String authToken){
        try{
            System.out.println("Validate");
            Jwts.parser()
                    .verifyWith((SecretKey) key())
                    .build()
                    .parseClaimsJws(authToken);

            return true;
        }catch (MalformedJwtException e){
    log.error("invalid jwt token :{}",e.getMessage());
        }catch (ExpiredJwtException e){
            log.error("jwt token is expire :{}",e.getMessage());
        }catch (UnsupportedJwtException e){
            log.error("jwt token is unsported :{}",e.getMessage());
        }catch (IllegalArgumentException e){
            log.error("jwt claims string is empty :{}",e.getMessage());
        }
  return false;
    }

}
