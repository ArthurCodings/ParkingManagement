package syx.common.utils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * JWT工具类
 * 用于生成和解析JWT令牌
 * 
 * @author syx
 */
@Slf4j
@Component
public class JwtUtil {
    
    /**
     * JWT密钥（从配置文件读取）
     */
    @Value("${jwt.secret:parkingManagementSecretKey123456}")
    private String secret;
    
    /**
     * JWT过期时间（毫秒）（从配置文件读取，默认7天）
     */
    @Value("${jwt.expiration:604800000}")
    private Long expiration;
    
    /**
     * 生成JWT令牌
     * 
     * @param userId 用户ID
     * @param phone 手机号
     * @param role 用户角色
     * @return JWT令牌
     */
    public String generateToken(String userId, String phone, String role) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", userId);
        claims.put("phone", phone);
        claims.put("role", role);
        
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + expiration);
        
        log.debug("生成JWT令牌 - 用户ID: {}, 角色: {}, 过期时间: {}", userId, role, expiryDate);
        
        return Jwts.builder()
                .setClaims(claims)
                .setSubject(userId)
                .setIssuedAt(now)
                .setExpiration(expiryDate)
                .signWith(SignatureAlgorithm.HS512, secret)
                .compact();
    }
    
    /**
     * 从JWT令牌中获取Claims
     * 
     * @param token JWT令牌
     * @return Claims对象
     */
    public Claims getClaimsFromToken(String token) {
        try {
            return Jwts.parser()
                    .setSigningKey(secret)
                    .parseClaimsJws(token)
                    .getBody();
        } catch (Exception e) {
            log.error("解析JWT令牌失败: {}", e.getMessage());
            return null;
        }
    }
    
    /**
     * 从JWT令牌中获取用户ID
     * 
     * @param token JWT令牌
     * @return 用户ID
     */
    public String getUserIdFromToken(String token) {
        Claims claims = getClaimsFromToken(token);
        return claims != null ? claims.get("userId", String.class) : null;
    }
    
    /**
     * 从JWT令牌中获取手机号
     * 
     * @param token JWT令牌
     * @return 手机号
     */
    public String getPhoneFromToken(String token) {
        Claims claims = getClaimsFromToken(token);
        return claims != null ? claims.get("phone", String.class) : null;
    }
    
    /**
     * 从JWT令牌中获取用户角色
     * 
     * @param token JWT令牌
     * @return 用户角色
     */
    public String getRoleFromToken(String token) {
        Claims claims = getClaimsFromToken(token);
        return claims != null ? claims.get("role", String.class) : null;
    }
    
    /**
     * 验证JWT令牌是否有效
     * 
     * @param token JWT令牌
     * @return 是否有效
     */
    public boolean validateToken(String token) {
        try {
            Claims claims = getClaimsFromToken(token);
            if (claims == null) {
                log.debug("Token验证失败: Claims为空");
                return false;
            }
            
            // 检查是否过期
            Date expiration = claims.getExpiration();
            Date now = new Date();
            boolean isValid = expiration.after(now);
            
            if (!isValid) {
                log.debug("Token已过期 - 过期时间: {}, 当前时间: {}", expiration, now);
            } else {
                log.debug("Token有效 - 过期时间: {}, 当前时间: {}", expiration, now);
            }
            
            return isValid;
        } catch (Exception e) {
            log.error("验证Token时发生异常: {}", e.getMessage());
            return false;
        }
    }
    
    /**
     * 检查JWT令牌是否过期
     * 
     * @param token JWT令牌
     * @return 是否过期
     */
    public boolean isTokenExpired(String token) {
        try {
            Claims claims = getClaimsFromToken(token);
            if (claims == null) {
                return true;
            }
            Date expiration = claims.getExpiration();
            return expiration.before(new Date());
        } catch (Exception e) {
            return true;
        }
    }
}

