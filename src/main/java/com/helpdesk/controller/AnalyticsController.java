
package com.helpdesk.controller;

import com.helpdesk.service.AnalyticsService;
import com.helpdesk.service.TicketActivityService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AnalyticsController {

    private final AnalyticsService analyticsService;
    private final TicketActivityService ticketActivityService;

    public AnalyticsController(
            AnalyticsService analyticsService,
            TicketActivityService ticketActivityService) {
        this.analyticsService = analyticsService;
        this.ticketActivityService = ticketActivityService;
    }

    @GetMapping("/admin/analytics")
    public String showAnalytics(Model model) {

        model.addAttribute(
                "statistics",
                analyticsService.getTicketStatistics()
        );

        model.addAttribute(
                "recentActivities",
                ticketActivityService.getAllActivities()
                        .stream()
                        .limit(8)
                        .toList()
        );

        return "analytics";
    }
}
