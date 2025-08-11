package com.springKanth.spring_sec_demo.service;

import com.springKanth.spring_sec_demo.dao.UserRepo;
import com.springKanth.spring_sec_demo.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    @Autowired
    private UserRepo repo;
    //For the below encoder object we can create it as a bean in security config class or we can do as below
    private BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(12);

    public User savUser(User user){
        user.setPassword("{bcrypt}" + encoder.encode(user.getPassword()));
        System.out.println(user.getPassword());
        return repo.save(user);

    }


}
