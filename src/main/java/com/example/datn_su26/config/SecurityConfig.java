package com.example.datn_su26.config;

import com.example.datn_su26.auth.ClientKeyAuthenticationEntryPoint;
import com.example.datn_su26.auth.PortalAuthenticationFailureHandler;
import com.example.datn_su26.auth.PortalAuthenticationSuccessHandler;
import com.example.datn_su26.auth.PortalLogoutHandler;
import com.example.datn_su26.auth.PortalLogoutSuccessHandler;
import com.example.datn_su26.auth.PortalSecurityContextRepository;
import com.example.datn_su26.auth.RoleAwareAccessDeniedHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            PortalAuthenticationSuccessHandler successHandler,
            PortalAuthenticationFailureHandler failureHandler,
            RoleAwareAccessDeniedHandler accessDeniedHandler,
            PortalSecurityContextRepository securityContextRepository,
            PortalLogoutHandler portalLogoutHandler,
            PortalLogoutSuccessHandler portalLogoutSuccessHandler) throws Exception {
        http
                .securityContext(securityContext -> securityContext
                        .securityContextRepository(securityContextRepository))
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers(
                                "/",
                                "/login",
                                "/dang-nhap",
                                "/quan-ly",
                                "/quan-ly/dang-nhap",
                                "/admin/dang-nhap",
                                "/nhan-vien/dang-nhap",
                                "/mua-hang",
                                "/mua-hang/dang-nhap",
                                "/mua-hang/dang-ky",
                                "/mua-hang/quen-mat-khau",
                                "/mua-hang/san-pham",
                                "/mua-hang/san-pham/**",
                                "/khach-hang/gio-hang",
                                "/khach-hang/gio-hang/**",
                                "/khach-hang/dat-hang",
                                "/khach-hang/don-hang",
                                "/khach-hang/don-hang/**",
                                "/access-denied",
                                "/css/**",
                                "/js/**",
                                "/images/**",
                                "/uploads/**").permitAll()
                        .requestMatchers(
                                "/admin/danh-muc",
                                "/admin/danh-muc/**",
                                "/admin/kich-thuoc",
                                "/admin/kich-thuoc/**",
                                "/admin/mau-sac",
                                "/admin/mau-sac/**",
                                "/admin/kieu-dang",
                                "/admin/kieu-dang/**",
                                "/admin/san-pham",
                                "/admin/san-pham/**",
                                "/admin/san-pham-chi-tiet",
                                "/admin/san-pham-chi-tiet/**",
                                "/admin/khach-hang",
                                "/admin/khach-hang/**",
                                "/admin/gio-hang",
                                "/admin/gio-hang/**",
                                "/admin/hoa-don",
                                "/admin/hoa-don/**",
                                "/admin/ma-giam-gia",
                                "/admin/ma-giam-gia/**",
                                "/admin/thong-ke").hasAnyRole("ADMIN", "NHAN_VIEN")
                        .requestMatchers("/admin/**").hasRole("ADMIN")
                        .requestMatchers("/nhan-vien/**").hasAnyRole("ADMIN", "NHAN_VIEN")
                        .requestMatchers("/khach-hang").hasRole("KHACH_HANG")
                        .requestMatchers("/khach-hang/**").hasRole("KHACH_HANG")
                        .anyRequest().authenticated())
                .formLogin(form -> form
                        .loginPage("/dang-nhap")
                        .loginProcessingUrl("/login")
                        .usernameParameter("email")
                        .passwordParameter("password")
                        .successHandler(successHandler)
                        .failureHandler(failureHandler)
                        .permitAll())
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .addLogoutHandler(portalLogoutHandler)
                        .logoutSuccessHandler(portalLogoutSuccessHandler)
                        .invalidateHttpSession(false)
                        .permitAll())
                .exceptionHandling(exception -> exception
                        .defaultAuthenticationEntryPointFor(
                                new ClientKeyAuthenticationEntryPoint("/admin/dang-nhap"),
                                PathPatternRequestMatcher.pathPattern("/admin/**"))
                        .defaultAuthenticationEntryPointFor(
                                new ClientKeyAuthenticationEntryPoint("/nhan-vien/dang-nhap"),
                                PathPatternRequestMatcher.pathPattern("/nhan-vien/**"))
                        .defaultAuthenticationEntryPointFor(
                                new ClientKeyAuthenticationEntryPoint("/mua-hang/dang-nhap"),
                                PathPatternRequestMatcher.pathPattern("/khach-hang/**"))
                        .accessDeniedHandler(accessDeniedHandler));

        return http.build();
    }
}
