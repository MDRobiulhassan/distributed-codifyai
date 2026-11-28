package com.codifyai.distributed.api_gateway.serviceimpl;

import com.codifyai.distributed.api_gateway.service.JwtGatewayService;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;

@Service
public class JwtGatewayServiceImpl implements JwtGatewayService {

    @Value("${jwt.secret-key}")
    private String secretKey;

    @Override
    public void validateToken(String token) {
        SecretKey key = Keys.hmacShaKeyFor(secretKey.getBytes(StandardCharsets.UTF_8));

        Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token);
    }
}
