package com.example.mansclothes.base.config;

import com.example.mansclothes.constant.UserConst;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SercurityConfig {
    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final AuthenticationProvider authenticationProvider;
    private final AuthenticationEntryPoint authenticationEntryPoint;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
                .exceptionHandling(customizer -> customizer.authenticationEntryPoint(authenticationEntryPoint))
                .csrf(AbstractHttpConfigurer::disable)
                .cors(Customizer.withDefaults())
                .authorizeHttpRequests(auth -> auth
                        // Cho phép không cần token cho trang login
                        .requestMatchers("/v1/login","/v1/register","/ws/**").permitAll()
                        .requestMatchers("/ws/**","socket").permitAll()
                        .requestMatchers("/v1/wishlist","/v1/wishlist/changeQuantity","/v1/wishlist/remove/{id}","/v1/wishlist/add")
                        .hasAnyAuthority("USER")
                        .requestMatchers("/all/dia-chi/get-phuong-xa/{idQuanHuyen}",
                                "/all/dia-chi/get-quan-huyen/{idThanhPho}","/all/dia-chi/get-tinh-thanh",
                                "/all/dia-chi/tinh-phi-van-chuyen","/all/order/create","/all/order/user","/all/order","all/order/updateStatus/{id}")
                        .hasAnyAuthority("USER","ADMIN","EMPLOYEE")
                        //.requestMatchers("/v1/login","/v1/register","/v1/user/product/findAll","/v1/user/product/all","/v1/user/product/{id}","/v2/category/findAll","/v2/category/{id}").permitAll()
                        .requestMatchers("/v1/**","/v2/category/**","/v2/brand/**","/v2/color/**","/v2/size/**").permitAll()
                        //.requestMatchers("/v1/login","/v1/register","/v1/user/product/findAll","/v2/category/findAll","/v2/category/{id}","/v2/brand/getall").permitAll()

                        // Yêu cầu token cho tất cả các API khác
                        .requestMatchers("/v2/**","/v1/sell/order").authenticated()
                )
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authenticationProvider(authenticationProvider)
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
                .build();
    }
}

