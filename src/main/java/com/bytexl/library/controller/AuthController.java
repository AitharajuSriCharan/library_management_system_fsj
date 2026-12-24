package com.bytexl.library.controller;

import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AuthController {

    @GetMapping("/")
    public String home(Authentication authentication) {
        return redirectByRoleOrLogin(authentication);
    }

    @GetMapping("/login")
    public String loginPage(Authentication authentication) {
        if (isAuthenticated(authentication)) {
            return redirectByRoleOrLogin(authentication);
        }
        return "login";
    }

    @GetMapping("/access-denied")
    public String accessDenied(Authentication authentication, Model model) {
        String dashboardUrl = "/login";
        if (isAuthenticated(authentication)) {
            if (hasRole(authentication, "ROLE_ADMIN")) {
                dashboardUrl = "/admin/dashboard";
            } else if (hasRole(authentication, "ROLE_STUDENT")) {
                dashboardUrl = "/student/dashboard";
            }
        }
        model.addAttribute("dashboardUrl", dashboardUrl);
        return "access-denied";
    }

    private String redirectByRoleOrLogin(Authentication authentication) {
        if (!isAuthenticated(authentication)) {
            return "redirect:/login";
        }
        if (hasRole(authentication, "ROLE_ADMIN")) {
            return "redirect:/admin/dashboard";
        }
        if (hasRole(authentication, "ROLE_STUDENT")) {
            return "redirect:/student/dashboard";
        }
        return "redirect:/login";
    }

    private boolean isAuthenticated(Authentication authentication) {
        return authentication != null
                && authentication.isAuthenticated()
                && !(authentication instanceof AnonymousAuthenticationToken);
    }

    private boolean hasRole(Authentication authentication, String roleName) {
        for (GrantedAuthority authority : authentication.getAuthorities()) {
            if (roleName.equals(authority.getAuthority())) {
                return true;
            }
        }
        return false;
    }
}
