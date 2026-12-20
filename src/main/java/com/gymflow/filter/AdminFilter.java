package com.gymflow.filter;

import jakarta.servlet.annotation.WebFilter;

/** Protects everything under /admin/ - only the gym OWNER may enter. */
@WebFilter(urlPatterns = {"/admin/*"})
public class AdminFilter extends RoleFilter {
    @Override
    protected String requiredRole() { return "OWNER"; }
}
