package com.harsh.mini_project.controller;

import com.harsh.mini_project.service.DashboardAnalyticsService;
import com.harsh.mini_project.service.RoadmapService;
import com.harsh.mini_project.service.RoadmapSuggestionService;
import com.harsh.mini_project.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ResponseBody;

import java.security.Principal;

@Controller
public class DashboardController {
    private final RoadmapService roadmapService;
    private final UserService userService;
    private final DashboardAnalyticsService dashboardAnalyticsService;
    private final RoadmapSuggestionService roadmapSuggestionService;

    public DashboardController(RoadmapService roadmapService,
                               UserService userService,
                               DashboardAnalyticsService dashboardAnalyticsService,
                               RoadmapSuggestionService roadmapSuggestionService) {
        this.roadmapService = roadmapService;
        this.userService = userService;
        this.dashboardAnalyticsService = dashboardAnalyticsService;
        this.roadmapSuggestionService = roadmapSuggestionService;
    }

    @GetMapping("/my-learning")
    public String myLearning(Model model, Principal principal) {
        if (principal == null) {
            model.addAttribute("isGuest", true);
            model.addAttribute("roadmaps", java.util.List.of());
            model.addAttribute("suggestionsByRoadmap", java.util.Map.of());
            return "my-learning";
        }
        model.addAttribute("isGuest", false);
        var user = userService.getByUsername(principal.getName());
        var roadmaps = roadmapService.getAllRoadmaps(user);
        var suggestionsByRoadmap = roadmapSuggestionService.getSuggestionsByRoadmap(user, roadmaps);
        model.addAttribute("roadmaps", roadmaps);
        model.addAttribute("suggestionsByRoadmap", suggestionsByRoadmap);
        return "my-learning";
    }

    @GetMapping("/dashboard-main")
    public String analyticsDashboard(Model model, Principal principal) {
        if (principal == null) {
            model.addAttribute("isGuest", true);
            model.addAttribute("userId", "");
            return "dashboard-main";
        }
        model.addAttribute("isGuest", false);
        model.addAttribute("userId", userService.getByUsername(principal.getName()).getId());
        return "dashboard-main";
    }

    @GetMapping("/dashboard/analytics/{userId}")
    @ResponseBody
    public ResponseEntity<?> analytics(@PathVariable Long userId, Principal principal) {
        var user = userService.getByUsername(principal.getName());
        if (!user.getId().equals(userId)) {
            return ResponseEntity.status(403).build();
        }
        return ResponseEntity.ok(dashboardAnalyticsService.getGlobalAnalyticsByUser(user));
    }
}
