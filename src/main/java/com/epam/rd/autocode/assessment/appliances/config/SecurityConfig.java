package com.epam.rd.autocode.assessment.appliances.config;

import com.epam.rd.autocode.assessment.appliances.security.ClearLegacySessionCookieFilter;
import com.epam.rd.autocode.assessment.appliances.security.CsrfCookieFilter;
import com.epam.rd.autocode.assessment.appliances.security.CustomUserDetailsService;
import com.epam.rd.autocode.assessment.appliances.security.JwtAuthenticationFilter;
import com.epam.rd.autocode.assessment.appliances.security.JwtAuthenticationSuccessHandler;
import com.epam.rd.autocode.assessment.appliances.security.JwtLogoutHandler;
import com.epam.rd.autocode.assessment.appliances.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationFailureHandler;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.authentication.session.NullAuthenticatedSessionStrategy;
import org.springframework.security.web.context.NullSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextHolderFilter;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfFilter;
import org.springframework.security.web.savedrequest.NullRequestCache;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true, securedEnabled = true)
@RequiredArgsConstructor
public class SecurityConfig {

    private final CustomUserDetailsService customUserDetailsService;

    @Value("${spring.h2.console.enabled:false}")
    private boolean h2ConsoleEnabled;

    @Value("${app.jwt.secret:appliance-store-dev-jwt-secret-key-at-least-32-bytes-long!}")
    private String jwtSecret;

    @Value("${app.jwt.expiration-ms:3600000}")
    private long jwtExpirationMs;

    @Value("${app.jwt.cookie-name:jwt}")
    private String jwtCookieName;

    @Value("${app.jwt.cookie-secure:false}")
    private boolean jwtCookieSecure;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public JwtService jwtService() {
        return new JwtService(jwtSecret, jwtExpirationMs, jwtCookieName, jwtCookieSecure);
    }

    @Bean
    public InMemoryUserDetailsManager inMemoryUserDetailsManager(PasswordEncoder passwordEncoder) {
        UserDetails admin = User.builder()
                .username("admin@store.com")
                .password(passwordEncoder.encode("Admin123!"))
                .roles("ADMIN", "EMPLOYEE")
                .build();

        UserDetails employee = User.builder()
                .username("employee@store.com")
                .password(passwordEncoder.encode("Employee123!"))
                .roles("EMPLOYEE")
                .build();

        UserDetails client = User.builder()
                .username("client@store.com")
                .password(passwordEncoder.encode("Client123!"))
                .roles("CLIENT")
                .build();

        return new InMemoryUserDetailsManager(admin, employee, client);
    }

    @Bean
    public DaoAuthenticationProvider databaseAuthProvider(PasswordEncoder passwordEncoder) {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(customUserDetailsService);
        provider.setPasswordEncoder(passwordEncoder);
        return provider;
    }

    @Bean
    public DaoAuthenticationProvider inMemoryAuthProvider(InMemoryUserDetailsManager inMemoryUserDetailsManager,
                                                          PasswordEncoder passwordEncoder) {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(inMemoryUserDetailsManager);
        provider.setPasswordEncoder(passwordEncoder);
        return provider;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http,
                                                   DaoAuthenticationProvider databaseAuthProvider,
                                                   DaoAuthenticationProvider inMemoryAuthProvider,
                                                   JwtService jwtService) throws Exception {
        CookieCsrfTokenRepository csrfRepo = CookieCsrfTokenRepository.withHttpOnlyFalse();
        csrfRepo.setCookiePath("/");
        csrfRepo.setCookieCustomizer(cookie -> cookie.sameSite("Lax"));

        SimpleUrlAuthenticationFailureHandler failureHandler =
                new SimpleUrlAuthenticationFailureHandler("/login?error=true");
        failureHandler.setAllowSessionCreation(false);

        http
                .authenticationProvider(databaseAuthProvider)
                .authenticationProvider(inMemoryAuthProvider)
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .securityContext(sc -> sc.securityContextRepository(new NullSecurityContextRepository()))
                .requestCache(rc -> rc.requestCache(new NullRequestCache()))
                .csrf(csrf -> {
                    csrf.csrfTokenRepository(csrfRepo);
                    csrf.sessionAuthenticationStrategy(new NullAuthenticatedSessionStrategy());
                    if (h2ConsoleEnabled) {
                        csrf.ignoringRequestMatchers("/h2-console/**");
                    }
                });

        if (h2ConsoleEnabled) {
            http.headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()));
        }

        http
                .authorizeHttpRequests(auth -> {
                    auth.requestMatchers("/", "/index", "/login", "/register", "/access-denied",
                            "/css/**", "/styles/**", "/js/**", "/images/**", "/error/**").permitAll();
                    if (h2ConsoleEnabled) {
                        auth.requestMatchers("/h2-console/**").permitAll();
                    }
                    auth.requestMatchers("/clients/**", "/employees/**", "/manufacturers/**").hasAnyRole("EMPLOYEE", "ADMIN")
                            .requestMatchers("/appliances/add", "/appliances/add-appliance",
                                    "/appliances/*/edit", "/appliances/*/delete").hasAnyRole("EMPLOYEE", "ADMIN")
                            .requestMatchers(HttpMethod.GET, "/appliances").hasAnyRole("CLIENT", "EMPLOYEE", "ADMIN")
                            .requestMatchers("/orders/*/assign-employee", "/orders/*/approve", "/orders/*/unapprove",
                                    "/orders/*/rows/*/quantity").hasAnyRole("EMPLOYEE", "ADMIN")
                            .requestMatchers("/orders/**").hasAnyRole("CLIENT", "EMPLOYEE", "ADMIN")
                            .anyRequest().authenticated();
                })
                .formLogin(form -> form
                        .loginPage("/login")
                        .successHandler(new JwtAuthenticationSuccessHandler(jwtService))
                        .failureHandler(failureHandler)
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .invalidateHttpSession(false)
                        .clearAuthentication(true)
                        .addLogoutHandler(new JwtLogoutHandler(jwtService))
                        .logoutSuccessUrl("/login?logout=true")
                        .permitAll()
                )
                .exceptionHandling(ex -> ex
                        .accessDeniedPage("/access-denied")
                )
                .addFilterBefore(new ClearLegacySessionCookieFilter(jwtCookieSecure), SecurityContextHolderFilter.class)
                .addFilterBefore(new JwtAuthenticationFilter(jwtService), UsernamePasswordAuthenticationFilter.class)
                .addFilterAfter(new CsrfCookieFilter(), CsrfFilter.class);

        return http.build();
    }
}
