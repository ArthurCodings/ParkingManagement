package syx.common.security;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import syx.common.filter.JwtAuthenticationFilter;

/**
 * Spring Security配置类
 * 配置安全策略和JWT认证过滤器
 * 
 * @author syx
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {
    
    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    
    /**
     * 配置安全过滤器链
     * 
     * @param http HttpSecurity对象
     * @return SecurityFilterChain
     * @throws Exception 异常
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // 禁用CSRF（因为使用JWT，不需要CSRF保护）
                .csrf(AbstractHttpConfigurer::disable)
                
                // 禁用表单登录
                .formLogin(AbstractHttpConfigurer::disable)
                
                // 禁用HTTP Basic认证
                .httpBasic(AbstractHttpConfigurer::disable)
                
                // 禁用默认登出
                .logout(AbstractHttpConfigurer::disable)
                
                // 配置会话管理（使用JWT，不需要Session）
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                
                // 配置请求授权
                .authorizeHttpRequests(auth -> auth
                        // 允许登录和注册接口匿名访问
                        .requestMatchers("/api/auth/login", "/api/auth/register").permitAll()
                        // 允许静态资源访问
                        .requestMatchers("/static/**", "/public/**").permitAll()
                        // 其他所有请求都需要认证（简化处理，不区分角色）
                        .anyRequest().authenticated())
                
                // 添加JWT认证过滤器
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
        
        return http.build();
    }
}

