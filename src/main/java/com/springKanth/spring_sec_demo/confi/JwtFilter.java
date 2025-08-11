package com.springKanth.spring_sec_demo.confi;

//Currently we are keeping our jwtFiler class in config, we can actually keep all our filters in separate package
//This filter need to be called for every request, The purpose is to verify the token

import com.springKanth.spring_sec_demo.service.JwtService;
import com.springKanth.spring_sec_demo.service.MyUserDetailsService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class JwtFilter extends OncePerRequestFilter {

    @Autowired
    JwtService jwtService;

    @Autowired
    ApplicationContext context;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {

        String authHeader = request.getHeader("Authorization");
        String token = null;
        String userName = null;

        //The token coming from the client will be having "Bearer " as the starting string, so we are checking it.
        if(authHeader != null && authHeader.startsWith("Bearer ")){
            //As the bearer plus a space , so we are removing that to get only out token
            token = authHeader.substring(7);
            userName = jwtService.extractUserName(token);
        }

        //we are checking "SecurityContextHolder.getContext().getAuthentication()" as we get authentication object from here only
        //So if Authentication obj is available no need check, if we dont do it then this goes to a cyclic process.
        //For Spring security it's all about authentication object, it dont cares about the JWT
        //So here we are generating the authentication object by using JWT
        if(userName != null && SecurityContextHolder.getContext().getAuthentication()==null) {

            UserDetails userDetails = context.getBean(MyUserDetailsService.class).loadUserByUsername(userName);

            if(jwtService.validateToken(token, userDetails)){

                //We are applying the JWT filter before to the UsernamePasswordAuthenticationFilter -> so we need to
                // generate this object from the JWT filter so that it uses in the next filter.
                UsernamePasswordAuthenticationToken authToken =
                        new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());

                //Below we are setting the details of the request object to the above token
                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                //So after getting the above token we need to set it to the SecurityContextHolder so that it can create the authentication object used by the spring security.
                SecurityContextHolder.getContext().setAuthentication(authToken);

            }
        }
        //Forwarding to the next filter
        filterChain.doFilter(request, response);

    }
}
