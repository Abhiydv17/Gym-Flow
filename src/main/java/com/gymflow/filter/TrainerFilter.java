package com.gymflow.filter;

import jakarta.servlet.annotation.WebFilter;

/** Protects everything under /trainer/ - only TRAINER users may enter. */
@WebFilter(urlPatterns = {"/trainer/*"})
public class TrainerFilter extends RoleFilter {
    @Override
    protected String requiredRole() { return "TRAINER"; }
}
