package com.shivaxdev.urlshortener.web.util;

import com.shivaxdev.urlshortener.domain.services.AppUserDetails;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

// Reads the current user's id and name from the SecurityContext principal.
// No database call — AppUserDetails carries these fields from login time.
@Component
public class SecurityUtils {

    private AppUserDetails principal() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || auth instanceof AnonymousAuthenticationToken) {
            return null;
        }
        return auth.getPrincipal() instanceof AppUserDetails ap ? ap : null;
    }

    public Long getCurrentUserId()   { AppUserDetails p = principal(); return p != null ? p.getId()   : null; }
    public String getCurrentUserName() { AppUserDetails p = principal(); return p != null ? p.getName() : null; }
}
