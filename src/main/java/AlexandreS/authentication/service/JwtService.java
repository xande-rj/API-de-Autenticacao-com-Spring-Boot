package AlexandreS.authentication.service;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import java.util.Date;

@Component
public class JwtService {
    private final String KEY ="my-super-secure-secret-key-for-jwt-signing-12345";

    private final long EX = 15*60*1000;

    public String generationToken(Long id){
        return Jwts.builder()
                .setSubject(String.valueOf(id)).setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis()+EX))
                .signWith(Keys.hmacShaKeyFor(KEY.getBytes())).compact();

    }
    public String extractId(String token){
        return Jwts.parserBuilder()
                .setSigningKey(KEY.getBytes()).build()
                .parseClaimsJws(token).getBody()
                .getSubject();
    }
}
