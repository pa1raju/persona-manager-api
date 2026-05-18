package com.acme.personamanager.service;

import com.acme.personamanager.domain.User;
import com.acme.personamanager.repo.UserRepository;
import com.acme.personamanager.web.error.ForbiddenException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.RequestScope;

/**
 * Request-scoped bean that resolves the current user from the X-User-Id header.
 *
 * NOTE: stub auth for the demo. In production, swap to JWT / session and
 * keep the same public surface so services don't change.
 */
@Component
@RequestScope
public class CurrentUser {

    private final HttpServletRequest request;
    private final UserRepository userRepo;
    private User cached;

    public CurrentUser(HttpServletRequest request, UserRepository userRepo) {
        this.request = request;
        this.userRepo = userRepo;
    }

    public String id() {
        return user().getId();
    }

    public User user() {
        if (cached != null) return cached;
        String header = request.getHeader("X-User-Id");
        if (header == null || header.isBlank()) {
            throw new ForbiddenException("Missing X-User-Id header");
        }
        cached = userRepo.findById(header)
            .orElseThrow(() -> new ForbiddenException("Unknown user: " + header));
        return cached;
    }

    public boolean isAdmin() { return user().isAdmin(); }
}
