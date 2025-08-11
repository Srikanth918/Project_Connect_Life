package com.springKanth.spring_sec_demo.service;

import com.springKanth.spring_sec_demo.dao.UserRepo;
import com.springKanth.spring_sec_demo.model.User;
import com.springKanth.spring_sec_demo.model.UserPrincipal;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class MyUserDetailsService implements UserDetailsService {

    @Autowired
    private UserRepo repo;


    //As loadByUsername returns the UserDetails object, therefore we need to create it
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = repo.findByUsername(username);

        if(user == null){
            System.out.println("User 404");
            throw new UsernameNotFoundException("User 404"); //we are sending the message inside the exception
        }

        //As we have to return the UserDetails type. As it is an interface we need to implement it
        return new UserPrincipal(user);
    }



}
