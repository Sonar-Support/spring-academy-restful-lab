package spring.academy.restful.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@EnableMethodSecurity
@Configuration
public class SecurityConfig {

    private static final String CUSTOMER_AUTHORITY = "SCOPE_rewards:CUSTOMER";
    private static final String BANKER_AUTHORITY = "SCOPE_rewards:BANKER";

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers(HttpMethod.GET, "/accounts/**").hasAnyAuthority(CUSTOMER_AUTHORITY, BANKER_AUTHORITY)
                        .requestMatchers(HttpMethod.POST, "/accounts/{accountId}/beneficiaries").hasAnyAuthority(CUSTOMER_AUTHORITY, BANKER_AUTHORITY)
                        .requestMatchers(HttpMethod.DELETE, "/accounts/{accountId}/beneficiaries/{beneficiaryId}").hasAnyAuthority(CUSTOMER_AUTHORITY, BANKER_AUTHORITY)
                        .requestMatchers(HttpMethod.PUT, "/accounts/{accountId}").hasAnyAuthority(CUSTOMER_AUTHORITY, BANKER_AUTHORITY)
                        .requestMatchers(HttpMethod.POST, "/accounts").hasAuthority(BANKER_AUTHORITY)
                        .requestMatchers(HttpMethod.DELETE, "/accounts/{accountId}").hasAuthority(BANKER_AUTHORITY)
                        .requestMatchers("/actuator/**").hasAuthority("SCOPE_rewards:PROMETHEUS")
                        .anyRequest().authenticated()
                )
                .oauth2ResourceServer((oauth2) -> oauth2.jwt(Customizer.withDefaults()));
        return http.build();
    }
}
