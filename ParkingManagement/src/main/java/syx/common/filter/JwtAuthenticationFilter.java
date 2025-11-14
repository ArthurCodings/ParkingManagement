package syx.common.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;
import syx.common.utils.JwtUtil;

import java.io.IOException;
import java.util.Collections;

/**
 * JWT认证过滤器
 * 拦截所有请求，验证JWT令牌的有效性
 * 
 * @author syx
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    
    private final JwtUtil jwtUtil;
    
    /**
     * JWT令牌请求头名称
     */
    private static final String TOKEN_HEADER = "Authorization";
    
    /**
     * JWT令牌前缀
     */
    private static final String TOKEN_PREFIX = "Bearer ";
    
    @Override
    protected void doFilterInternal(HttpServletRequest request, 
                                    HttpServletResponse response, 
                                    FilterChain filterChain) throws ServletException, IOException {
        
        String requestUri = request.getRequestURI();
        log.debug("处理请求: {} {}", request.getMethod(), requestUri);
        
        // 1. 从请求头获取JWT令牌
        String token = getTokenFromRequest(request);
        
        if (StringUtils.hasText(token)) {
            log.debug("检测到Token: {}...", token.substring(0, Math.min(20, token.length())));
            
            // 2. 验证令牌
            boolean isValid = jwtUtil.validateToken(token);
            log.debug("Token验证结果: {}", isValid);
            
            if (isValid) {
                try {
                    // 从令牌中获取用户信息
                    String userId = jwtUtil.getUserIdFromToken(token);
                    String role = jwtUtil.getRoleFromToken(token);
                    
                    log.debug("从Token中解析 - 用户ID: {}, 角色: {}", userId, role);
                    
                    // 构建认证对象（这里简化处理，只设置用户ID和角色）
                    SimpleGrantedAuthority authority = new SimpleGrantedAuthority("ROLE_" + role.toUpperCase());
                    UsernamePasswordAuthenticationToken authentication = 
                            new UsernamePasswordAuthenticationToken(userId, null, Collections.singletonList(authority));
                    
                    // 设置到Spring Security上下文
                    SecurityContextHolder.getContext().setAuthentication(authentication);
                    
                    log.info("JWT认证成功 - 用户ID: {}, 角色: {}, 请求: {}", userId, role, requestUri);
                } catch (Exception e) {
                    log.error("JWT认证处理失败", e);
                }
            } else {
                log.warn("Token验证失败，请求: {}", requestUri);
            }
        } else {
            log.debug("未检测到Token，请求: {}", requestUri);
        }
        
        // 3. 继续执行过滤器链
        filterChain.doFilter(request, response);
    }
    
    /**
     * 从请求中获取JWT令牌
     * 
     * @param request HTTP请求
     * @return JWT令牌，如果不存在则返回null
     */
    private String getTokenFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader(TOKEN_HEADER);
        
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith(TOKEN_PREFIX)) {
            return bearerToken.substring(TOKEN_PREFIX.length());
        }
        
        return null;
    }
}

