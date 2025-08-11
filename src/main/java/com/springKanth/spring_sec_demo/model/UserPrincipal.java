package com.springKanth.spring_sec_demo.model;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.Collections;
import java.util.List;

public class UserPrincipal implements UserDetails {

    //To get the instant access with the User object
    private User user;

    public UserPrincipal(User user) {

        this.user = user;
    }

    //Actually we haven't configured the authority in the User, i.e., we can have an extra column with the authority and we can handle it here.And makes much more sense
    //Now we are hard coding the authority here
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {

        //This method needs to return the collection, the singleton expects the GrantedAuthority which is an interface and simpleGrantedAuthority is the class which implements the grantedAuthority
        return Collections.singleton(new SimpleGrantedAuthority("USER"));
    }

    @Override
    public String getPassword() {
        return user.getPassword();
    }

    @Override
    public String getUsername() {
        return user.getUsername();
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
}
