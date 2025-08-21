package com.springKanth.spring_sec_demo.confi;


import io.jsonwebtoken.Jwt;
import lombok.NoArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.NoOpPasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
//import org.springframework.web.cors.reactive.CorsConfigurationSource;
//import org.springframework.web.cors.reactive.UrlBasedCorsConfigurationSource;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.List;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Autowired
    private UserDetailsService userDetailsService;

    @Autowired
    private JwtFilter jwtFiler;

    //becoz of the below method we are fetching the users from DB in a dynamic way.
    public AuthenticationProvider authProvider() {

        //The below object type indirectly implements the AuthenticationProvider -> interface
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();

        //The below line of code searches for the user details which we have previously done in the commented method in a static way.
        //Now we have to do the implementation for the user detail service interface
        provider.setUserDetailsService(userDetailsService);
        //currently we are using the NoOp password encoder which is only for our learning pusrpose, we can mention whatever encoder we want
//        provider.setPasswordEncoder(NoOpPasswordEncoder.getInstance());
        provider.setPasswordEncoder(new BCryptPasswordEncoder(12));

        return provider;

    }




    //The entire spring security works under the security chain
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        //Below is configured for JSP pages

//        http
//                .authorizeHttpRequests(auth -> auth
//                        .requestMatchers("/register", "/register/**").permitAll()
//                        .anyRequest().authenticated()
//                )
//                .formLogin(form -> form
//                        .loginPage("/jsp-login")               // GET -> show jsp-login.jsp
//                        .loginProcessingUrl("/login")      // POST -> process credentials
//                        .permitAll()
//                )
//                .logout(logout -> logout.permitAll());
//
//        return http.build();
//        http.csrf(csrf -> csrf.disable());
//
//        http.authorizeHttpRequests(request -> request
//                .requestMatchers("/register", "/jsp-login", "/jsp-register", "/llm-api").permitAll()
//                .anyRequest().authenticated()
//        );
//
//        http.formLogin(form -> form
//                .loginPage("/jsp-login")              // GET mapping for JSP login page
//                .loginProcessingUrl("/process-login") // POST form action (avoid /login conflict)
//                .defaultSuccessUrl("/home", true)     // Redirect after login
//                .permitAll()
//        );
//
//        http.logout(logout -> logout
//                .logoutUrl("/logout")
//                .logoutSuccessUrl("/jsp-login")
//                .permitAll()
//        );
//
//        http.authenticationProvider(authProvider());
//
//        return http.build();


//Below code is when we we dont use JSP pages
        http.csrf(AbstractHttpConfigurer::disable); //By doing this we are disabling the CSRF - TOKEN

        http.cors(Customizer.withDefaults()); //By doing this we are disabling the CORS - Cross Origin Resource Sharing
        http.authorizeHttpRequests(request -> request
                .requestMatchers("/register", "/login",  "/llm-api") //ode here is when we wanted to access the register link , we dont need to login
                .permitAll()
                .anyRequest().authenticated()); //Here we are enabling all the requests with security

//        http.formLogin(Customizer.withDefaults());

        //by the below line, we get the basic pop up which need the login details without the login form
//        http.httpBasic(Customizer.withDefaults());

        //When we are using the below session management we should not use the above form login, we should use restapi for all the requests also it makes our session stateless
        http.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS));

        http.addFilterBefore(jwtFiler, UsernamePasswordAuthenticationFilter.class);

        http.authenticationProvider(authProvider());

        //we can also have the buildup pattern

        return http.build();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    //In the below method, UserDetailsService which checks about the credential details about the user in the application.properties file,
    // when we are configuring it here then it won't check in the application.properties file, even if we dont mention the login details in the below method
//    @Bean
//    public UserDetailsService userDetailsService(){
//
//        UserDetails user = User
//                .withDefaultPasswordEncoder()
//                .username("Srikanth")
//                .password("s@123")
//                .roles("USER")
//                .build();
//
//        UserDetails admin = User
//                .withDefaultPasswordEncoder()
//                .username("admin")
//                .password("admin@123")
//                .roles("ADMIN")
//                .build();
//
//        // the below object indirectly implements the userdetailservice class
//        return new InMemoryUserDetailsManager(user ,admin);
//    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(List.of("http://localhost:3001")); // React app
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("Authorization", "Content-Type"));
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

}
