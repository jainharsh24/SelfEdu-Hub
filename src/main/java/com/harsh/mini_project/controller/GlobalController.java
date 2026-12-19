package com.harsh.mini_project.controller;

import com.harsh.mini_project.model.AppUser;
import com.harsh.mini_project.model.Roadmap;
import com.harsh.mini_project.model.Topic;
import com.harsh.mini_project.service.GlobalRoadmapService;
import com.harsh.mini_project.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Controller
public class GlobalController {

    private final GlobalRoadmapService globalRoadmapService;
    private final UserService userService;

    public GlobalController(GlobalRoadmapService globalRoadmapService, UserService userService) {
        this.globalRoadmapService = globalRoadmapService;
        this.userService = userService;
    }

    @GetMapping("/dashboard")
    public String redirectDashboard() {
        return "redirect:/global";
    }

    @GetMapping("/global")
    public String globalPage(@RequestParam(name = "q", required = false) String query,
                             @RequestParam(name = "stream", required = false) String stream,
                             @RequestParam(name = "year", required = false) String year,
                             @RequestParam(name = "weeks", required = false) String weeks,
                             Model model,
                             Principal principal) {
        List<Roadmap> allPublic = globalRoadmapService.getAllPublicRoadmaps();
        List<Roadmap> filtered = globalRoadmapService.searchPublicRoadmaps(query, stream, year, weeks);

        Map<Long, Integer> weekCounts = new HashMap<>();
        Map<Long, Integer> topicCounts = new HashMap<>();
        for (Roadmap r : filtered) {
            weekCounts.put(r.getId(), globalRoadmapService.resolveWeekCount(r));
            topicCounts.put(r.getId(), globalRoadmapService.resolveTopicCount(r));
        }

        boolean isGuest = principal == null;
        Map<Long, Long> clonedIds = Map.of();
        if (!isGuest) {
            AppUser user = userService.getByUsername(principal.getName());
            clonedIds = globalRoadmapService.getClonedRoadmapIdsBySource(user);
        }

        model.addAttribute("isGuest", isGuest);
        model.addAttribute("roadmaps", filtered);
        model.addAttribute("totalCatalogCount", allPublic.size());
        model.addAttribute("weekCounts", weekCounts);
        model.addAttribute("topicCounts", topicCounts);
        model.addAttribute("clonedIds", clonedIds);
        model.addAttribute("streams", globalRoadmapService.getDistinctStreams(allPublic));
        model.addAttribute("years", globalRoadmapService.getDistinctYears(allPublic));
        model.addAttribute("query", query == null ? "" : query);
        model.addAttribute("selectedStream", stream == null ? "" : stream);
        model.addAttribute("selectedYear", year == null ? "" : year);
        model.addAttribute("selectedWeeks", weeks == null ? "" : weeks);
        return "global";
    }

    @GetMapping("/global/{id}")
    public String previewGlobalRoadmap(@PathVariable Long id, Model model, Principal principal) {
        Roadmap roadmap;
        try {
            roadmap = globalRoadmapService.getPublicRoadmap(id);
        } catch (IllegalArgumentException ex) {
            return "redirect:/global";
        }

        boolean isGuest = principal == null;
        Long existingCloneId = null;
        if (!isGuest) {
            AppUser user = userService.getByUsername(principal.getName());
            existingCloneId = globalRoadmapService.getClonedRoadmapIdsBySource(user).get(roadmap.getId());
        }

        model.addAttribute("isGuest", isGuest);
        model.addAttribute("roadmap", roadmap);
        model.addAttribute("weekCount", globalRoadmapService.resolveWeekCount(roadmap));
        model.addAttribute("topicCount", globalRoadmapService.resolveTopicCount(roadmap));
        model.addAttribute("weekGroups", groupByWeek(roadmap.getTopics()));
        model.addAttribute("existingCloneId", existingCloneId);
        return "global-preview";
    }

    @PostMapping("/global/{id}/clone")
    public String cloneRoadmap(@PathVariable Long id, Principal principal, RedirectAttributes redirectAttributes) {
        if (principal == null) {
            return "redirect:/login";
        }
        AppUser user = userService.getByUsername(principal.getName());
        try {
            GlobalRoadmapService.CloneResult result = globalRoadmapService.cloneToUser(id, user);
            if (result.ownedByUser()) {
                redirectAttributes.addFlashAttribute("infoMessage", "This is your roadmap shared on Global. Opened it in My Learning.");
            } else if (result.newlyCreated()) {
                redirectAttributes.addFlashAttribute("infoMessage", "Added to your learning library from Global.");
            } else {
                redirectAttributes.addFlashAttribute("infoMessage", "You already have this roadmap in My Learning. Opened your copy.");
            }
            return "redirect:/roadmaps/" + result.roadmap().getId();
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", "That global roadmap is no longer available.");
            return "redirect:/global";
        }
    }

    private List<WeekGroup> groupByWeek(List<Topic> topics) {
        Map<Integer, List<Topic>> grouped = new LinkedHashMap<>();
        for (Topic topic : topics) {
            grouped.computeIfAbsent(topic.getWeekNumber(), key -> new ArrayList<>()).add(topic);
        }
        List<WeekGroup> result = new ArrayList<>();
        for (Map.Entry<Integer, List<Topic>> entry : grouped.entrySet()) {
            result.add(new WeekGroup(entry.getKey(), entry.getValue()));
        }
        return result;
    }

    public record WeekGroup(int weekNumber, List<Topic> topics) {
    }
}
