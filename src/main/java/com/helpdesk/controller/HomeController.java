
package com.helpdesk.controller;

import com.helpdesk.service.AnalyticsService;
import com.helpdesk.service.TicketActivityService;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    private final AnalyticsService analyticsService;
    private final TicketActivityService ticketActivityService;

    public HomeController(AnalyticsService analyticsService,
                          TicketActivityService ticketActivityService) {
        this.analyticsService = analyticsService;
        this.ticketActivityService = ticketActivityService;
    }

    @GetMapping("/")
    public String showDashboard(Authentication authentication, Model model) {

        if (authentication == null || !authentication.isAuthenticated()) {
            return "redirect:/login";
        }

        boolean isAdmin = authentication.getAuthorities()
                .stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        boolean isAgent = authentication.getAuthorities()
                .stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_AGENT"));

        if (isAdmin) {
            model.addAttribute("statistics",
                    analyticsService.getTicketStatistics());

            model.addAttribute("recentActivities",
                    ticketActivityService.getAllActivities()
                            .stream().limit(8).toList());

            return "dashboard";
        }

       if (isAgent) {
    return "redirect:/agent/dashboard";
}

        return "customer-dashboard";
    }
}