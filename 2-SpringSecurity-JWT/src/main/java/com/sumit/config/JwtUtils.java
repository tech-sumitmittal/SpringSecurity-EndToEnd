package com.sumit.config;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import java.util.Date;
import java.util.List;

@Component
public class JwtUtils {

    private static final String SECRET_KEY = "140065b62f17efc32a5e129e83af415a7c512a7c96e82f5875c9d7cbdf6154ff";
    private static final long EXPIRATION_TIME_MS = 1000 * 60 * 60; // 1 hour

    public String generateToken(UserDetails userDetails) {
        List<String> authorities = userDetails
                                    .getAuthorities()
                                    .stream()
                                    .map(GrantedAuthority::getAuthority)
                                    .toList();

        return Jwts.builder()
                .subject(userDetails.getUsername())                                             // claim automatically added by JJWT : user’s email/username
                .claim("authorities", authorities)                                           // only this is a custom claim
                .issuedAt(new Date())                                                           // claim automatically added by JJWT : token creation timestamp
                .expiration(new Date(System.currentTimeMillis() + EXPIRATION_TIME_MS))          // claim automatically added by JJWT : token expiry
                .signWith(Keys.hmacShaKeyFor(Decoders.BASE64.decode(SECRET_KEY)), Jwts.SIG.HS256)
                .compact();
    }

    public String extractUsername(String token) {
        return getClaims(token).getSubject();
    }

    // claims are the pieces of information you’re storing inside the token
    // Get all claims (Subject + Authorities + IssuedAt + Expiration) from JWT
    //      sub → identifies the user                     ex: "sumit@example.com"
    //      authorities → permissions for that user       ex: ["VIEWACCOUNT", "VIEWBALANCE"]
    //      iat → issued timestamp                        ex: 1700000000
    //      exp → expiry timestamp                        ex: 1700000000
    private Claims getClaims(String token) {
        return Jwts.parser()
                   .verifyWith(Keys.hmacShaKeyFor(Decoders.BASE64.decode(SECRET_KEY)))
                   .build()
                   .parseSignedClaims(token)
                   .getPayload();
    }

    public boolean isTokenValid(String token, UserDetails userDetails) {
        Claims claims = getClaims(token);
        return claims.getSubject().equals(userDetails.getUsername()) && !claims.getExpiration().before(new Date());
    }

}