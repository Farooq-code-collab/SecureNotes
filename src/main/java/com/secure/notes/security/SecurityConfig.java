package com.secure.notes.security;

import com.secure.notes.config.OAuth2LoginSuccessHandler;
import com.secure.notes.entities.AppRole;
import com.secure.notes.entities.Role;
import com.secure.notes.entities.User;
import com.secure.notes.repositories.RoleRepository;
import com.secure.notes.repositories.UserRepository;
import com.secure.notes.security.jwt.AuthEntryPointJwt;
import com.secure.notes.security.jwt.AuthTokenFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.provisioning.JdbcUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.authentication.www.BasicAuthenticationFilter;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;

import javax.sql.DataSource;
import java.time.LocalDate;


@Configuration
@EnableMethodSecurity
public class SecurityConfig {
    @Autowired
    private AuthEntryPointJwt unauthorizedHandler;
    @Autowired
    @Lazy
    public OAuth2LoginSuccessHandler oAuth2LoginSuccessHandler;

    @Bean
    public AuthTokenFilter authenticationJwtTokenFilter() {
        return new AuthTokenFilter();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration) throws Exception {
        return authenticationConfiguration.getAuthenticationManager();
    }

    @Bean
    public  BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http,OAuth2LoginSuccessHandler oAuth2LoginSuccessHandler) throws Exception {

//        http.csrf(csrf -> csrf.csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse()))
//                .sessionManagement(session ->
//                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
//                );
        http
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                );

        http.cors(Customizer.withDefaults());
  http.csrf(csrf-> csrf.disable());
              http  .authorizeHttpRequests(auth -> auth
                        //.requestMatchers("/hello").permitAll()
                        .requestMatchers("/admin/**").denyAll()
                              .requestMatchers("/api/auth/public/**").permitAll()
                              .requestMatchers("/oauth2/**").permitAll()
                        .anyRequest().authenticated()

                )
                      .oauth2Login((oauth)->{
                            oauth.successHandler(oAuth2LoginSuccessHandler);
                      })
                .addFilterBefore(new CustomLoggingFilter(), UsernamePasswordAuthenticationFilter.class)
                //.addFilterAfter(new RequestValidationFilter(), CustomLoggingFilter.class)
                .httpBasic(Customizer.withDefaults());
        http.exceptionHandling(exception -> exception.authenticationEntryPoint(unauthorizedHandler));
        http.addFilterBefore(authenticationJwtTokenFilter(), UsernamePasswordAuthenticationFilter.class);
              //  .formLogin(Customizer.withDefaults());

        return http.build();

    }
  /*  @Bean
    public UserDetailsService userDetailsService(DataSource dataSource) {
        //InMemoryUserDetailsManager manager =new InMemoryUserDetailsManager();
        JdbcUserDetailsManager manager =
                new JdbcUserDetailsManager(dataSource);
        if (!manager.userExists("user1")) {
            manager.createUser(
                    User.withUsername("user1")
                            .password("{noop}password1")
                            .roles("USER")
                            .build()
            );
        }
        if (!manager.userExists("admin")) {
            manager.createUser(
                    User.withUsername("admin")
                            .password("{noop}adminPass")
                            .roles("ADMIN")
                            .build()
            );
        }
        return manager;
    }*/
  @Bean
  public CommandLineRunner initData(RoleRepository roleRepository, UserRepository userRepository, PasswordEncoder passwordEncoder) {
      return args -> {
          Role userRole = roleRepository.findByRoleName(AppRole.ROLE_USER)
                  .orElseGet(() -> roleRepository.save(new Role(AppRole.ROLE_USER)));

          Role adminRole = roleRepository.findByRoleName(AppRole.ROLE_ADMIN)
                  .orElseGet(() -> roleRepository.save(new Role(AppRole.ROLE_ADMIN)));

          if (!userRepository.existsByUserName("user1")) {
             User user1 = new User("user1", "user1@example.com",passwordEncoder.encode("password1"));
              user1.setAccountNonLocked(false);
              user1.setAccountNonExpired(true);
              user1.setCredentialsNonExpired(true);
              user1.setEnabled(true);
              user1.setCredentialsExpiryDate(LocalDate.now().plusYears(1));
              user1.setAccountExpiryDate(LocalDate.now().plusYears(1));
              user1.setTwoFactorEnabled(false);
              user1.setSignUpMethod("email");
              user1.setRole(userRole);
              userRepository.save(user1);
          }

          if (!userRepository.existsByUserName("admin")) {
             User admin = new User("admin", "admin@example.com", passwordEncoder.encode("adminPass"));
              admin.setAccountNonLocked(true);
              admin.setAccountNonExpired(true);
              admin.setCredentialsNonExpired(true);
              admin.setEnabled(true);
              admin.setCredentialsExpiryDate(LocalDate.now().plusYears(1));
              admin.setAccountExpiryDate(LocalDate.now().plusYears(1));
              admin.setTwoFactorEnabled(false);
              admin.setSignUpMethod("email");
              admin.setRole(adminRole);
              userRepository.save(admin);
          }
      };
  }

}

