package com.gymflow.filter;

import jakarta.servlet.annotation.WebFilter;

/** Protects everything under /member/ - only MEMBER users may enter. */
@WebFilter(urlPatterns = {"/member/*"})
public class MemberFilter extends RoleFilter {
    @Override
    protected String requiredRole() { return "MEMBER"; }
}
