package com.springKanth.spring_sec_demo.dao;

import com.springKanth.spring_sec_demo.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepo extends JpaRepository<User, Integer> {

    //As we need to put our username as primary key becoz we are authenticating using the username, but we have mistakenly kept id as primarkey.
    //The Below code word but if we keep username as primary key it makes much more sense
    User findByUsername(String Username);
    User findByEmail(String email);


}
