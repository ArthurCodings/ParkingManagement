package syx;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.junit.jupiter.api.Test;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * JWT测试类
 * 用于测试JWT令牌的生成和解析
 */
public class JwtTest {
    
    private final String secret = "parkingManagementSecretKey123456789";
    private final Long expiration = 604800000L; // 7天
    
    @Test
    public void testGenerateAndValidateToken() {
        // 生成token
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", "200000001");
        claims.put("phone", "13912345678");
        claims.put("role", "user");
        
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + expiration);
        
        String token = Jwts.builder()
                .setClaims(claims)
                .setSubject("200000001")
                .setIssuedAt(now)
                .setExpiration(expiryDate)
                .signWith(SignatureAlgorithm.HS512, secret)
                .compact();
        
        System.out.println("生成的Token: " + token);
        System.out.println("当前时间: " + now);
        System.out.println("过期时间: " + expiryDate);
        
        // 解析token
        try {
            Claims parsedClaims = Jwts.parser()
                    .setSigningKey(secret)
                    .parseClaimsJws(token)
                    .getBody();
            
            System.out.println("\n解析成功！");
            System.out.println("用户ID: " + parsedClaims.get("userId"));
            System.out.println("手机号: " + parsedClaims.get("phone"));
            System.out.println("角色: " + parsedClaims.get("role"));
            System.out.println("过期时间: " + parsedClaims.getExpiration());
            System.out.println("是否过期: " + parsedClaims.getExpiration().before(new Date()));
            
        } catch (Exception e) {
            System.err.println("解析失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
}

