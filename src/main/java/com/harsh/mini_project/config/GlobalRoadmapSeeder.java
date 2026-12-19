package com.harsh.mini_project.config;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.harsh.mini_project.model.Level;
import com.harsh.mini_project.model.Roadmap;
import com.harsh.mini_project.model.RoadmapStatus;
import com.harsh.mini_project.model.Topic;
import com.harsh.mini_project.repository.RoadmapRepository;
import com.harsh.mini_project.service.PredefinedRoadmapData;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

@Component
public class GlobalRoadmapSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(GlobalRoadmapSeeder.class);
    private static final String CATALOG_AUTHOR = "SelfEdu Catalog";
    private static final String COMP_STREAM = "Computer Engineering";
    private static final Set<String> LOWER_WORDS = Set.of("and", "of", "in", "for", "to", "with", "on");

    private final RoadmapRepository roadmapRepository;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public GlobalRoadmapSeeder(RoadmapRepository roadmapRepository) {
        this.roadmapRepository = roadmapRepository;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        int thirdYearCount = seedThirdYearSubjects();
        int fourthYearCount = seedFourthYearSyllabus();
        if (thirdYearCount > 0 || fourthYearCount > 0) {
            log.info("Global catalog seeded: {} new 3rd-year subjects, {} new 4th-year courses.", thirdYearCount, fourthYearCount);
        }
    }

    private int seedThirdYearSubjects() {
        int created = 0;
        Map<String, List<String>> sorted = new TreeMap<>(PredefinedRoadmapData.CATALOG);
        for (Map.Entry<String, List<String>> entry : sorted.entrySet()) {
            String rawKey = entry.getKey();
            List<String> allTopics = entry.getValue();
            if (allTopics == null || allTopics.isEmpty()) {
                continue;
            }
            String slug = rawKey.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "-").replaceAll("^-|-$", "");
            String catalogKey = "te-comp-" + slug;
            if (roadmapRepository.findByCatalogKey(catalogKey).isPresent()) {
                continue;
            }

            // Divide evenly into ~3-4 topics per week without dropping any topic.
            int totalTopics = allTopics.size();
            int weekCount = Math.max(1, (int) Math.ceil(totalTopics / 4.0));
            int baseSize = totalTopics / weekCount;
            int remainder = totalTopics % weekCount;

            Roadmap roadmap = new Roadmap();
            roadmap.setFieldName(toTitleCase(rawKey));
            roadmap.setLevel(Level.INTERMEDIATE);
            roadmap.setDurationMonths(Math.max(1, (int) Math.ceil(weekCount / 4.0)));
            roadmap.setStatus(RoadmapStatus.NOT_STARTED);
            roadmap.setProgressPercent(0.0);
            roadmap.setCreatedAt(LocalDateTime.now());
            roadmap.setUser(null);
            roadmap.setPublic(true);
            roadmap.setStream(COMP_STREAM);
            roadmap.setYearTag("3rd Year");
            roadmap.setAuthorName(CATALOG_AUTHOR);
            roadmap.setCatalogKey(catalogKey);
            roadmap.setWeekCount(weekCount);
            roadmap.setCloneCount(0);
            roadmap.setInputSignature("catalog|" + catalogKey);

            int cursor = 0;
            for (int w = 1; w <= weekCount; w++) {
                int chunkSize = baseSize + (w <= remainder ? 1 : 0);
                List<String> chunk = new ArrayList<>(allTopics.subList(cursor, cursor + chunkSize));
                cursor += chunkSize;

                Topic topic = new Topic();
                topic.setWeekNumber(w);
                topic.setTopicName(buildWeekTitle(w, chunk));
                topic.setMilestone("Complete all " + chunk.size() + " core topics for Week " + w + ".");
                topic.setSubtopics(chunk);
                topic.setCompleted(false);
                roadmap.addTopic(topic);
            }

            roadmapRepository.save(roadmap);
            created++;
        }
        return created;
    }

    private int seedFourthYearSyllabus() {
        ClassPathResource resource = new ClassPathResource("data/fourth-year-syllabus.json");
        if (!resource.exists()) {
            log.warn("Missing data/fourth-year-syllabus.json; skipping 4th-year seeding.");
            return 0;
        }
        int created = 0;
        try (InputStream is = resource.getInputStream()) {
            List<SyllabusCourse> courses = objectMapper.readValue(is, new TypeReference<>() {});
            for (SyllabusCourse course : courses) {
                if (course.catalogKey() == null || course.catalogKey().isBlank()) {
                    continue;
                }
                if (roadmapRepository.findByCatalogKey(course.catalogKey()).isPresent()) {
                    continue;
                }

                int weekCount = course.weeks() == null ? 0 : course.weeks().size();
                Roadmap roadmap = new Roadmap();
                roadmap.setFieldName(course.title());
                roadmap.setLevel(parseLevel(course.level()));
                roadmap.setDurationMonths(Math.max(1, (int) Math.ceil(weekCount / 4.0)));
                roadmap.setStatus(RoadmapStatus.NOT_STARTED);
                roadmap.setProgressPercent(0.0);
                roadmap.setCreatedAt(LocalDateTime.now());
                roadmap.setUser(null);
                roadmap.setPublic(true);
                roadmap.setStream(course.stream() != null ? course.stream() : COMP_STREAM);
                roadmap.setYearTag(course.yearTag() != null ? course.yearTag() : "4th Year");
                roadmap.setSemesterTag(course.semesterTag());
                roadmap.setCourseCode(course.courseCode());
                roadmap.setAuthorName(CATALOG_AUTHOR);
                roadmap.setCatalogKey(course.catalogKey());
                roadmap.setWeekCount(weekCount);
                roadmap.setCloneCount(0);
                roadmap.setInputSignature("catalog|" + course.catalogKey());

                if (course.weeks() != null) {
                    for (SyllabusWeek week : course.weeks()) {
                        Topic topic = new Topic();
                        topic.setWeekNumber(week.week());
                        topic.setTopicName(week.topic());
                        topic.setMilestone(week.milestone());
                        topic.setSubtopics(week.subtopics() != null ? new ArrayList<>(week.subtopics()) : new ArrayList<>());
                        topic.setCompleted(false);
                        roadmap.addTopic(topic);
                    }
                }

                roadmapRepository.save(roadmap);
                created++;
            }
        } catch (Exception ex) {
            log.error("Failed to seed 4th-year syllabus from JSON", ex);
        }
        return created;
    }

    private String buildWeekTitle(int weekNumber, List<String> chunk) {
        if (chunk.isEmpty()) {
            return "Week " + weekNumber;
        }
        String first = chunk.get(0);
        String last = chunk.get(chunk.size() - 1);
        if (chunk.size() == 1 || first.equals(last)) {
            return first;
        }
        return first + " to " + last;
    }

    private String toTitleCase(String input) {
        String[] words = input.trim().split("\\s+");
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < words.length; i++) {
            String w = words[i].toLowerCase(Locale.ROOT);
            if (i > 0) {
                sb.append(' ');
            }
            if (i > 0 && LOWER_WORDS.contains(w)) {
                sb.append(w);
            } else {
                sb.append(Character.toUpperCase(w.charAt(0))).append(w.substring(1));
            }
        }
        return sb.toString();
    }

    private Level parseLevel(String raw) {
        if (raw == null || raw.isBlank()) {
            return Level.INTERMEDIATE;
        }
        try {
            return Level.valueOf(raw.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            return Level.INTERMEDIATE;
        }
    }

    private record SyllabusCourse(
            String catalogKey,
            String courseCode,
            String title,
            String stream,
            String yearTag,
            String semesterTag,
            String level,
            List<SyllabusWeek> weeks
    ) {
    }

    private record SyllabusWeek(
            int week,
            String topic,
            String milestone,
            List<String> subtopics
    ) {
    }
}
