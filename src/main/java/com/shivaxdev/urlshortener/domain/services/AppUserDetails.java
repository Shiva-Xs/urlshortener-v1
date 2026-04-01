package com.shivaxdev.urlshortener.domain.services;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.User;

import java.util.Collection;

// Extends Spring's User so we can carry id + name through the SecurityContext
// without an extra DB round-trip on every authenticated request.
public class AppUserDetails extends User {

    private final Long id;
    private final String name;

    public AppUserDetails(String email, String password,
                          Collection<? extends GrantedAuthority> authorities,
                          Long id, String name) {
        super(email, password, authorities);
        this.id = id;
        this.name = name;
    }

    public Long getId()   { return id; }
    public String getName() { return name; }
}
