package com.harsh.mini_project.service;

import com.harsh.mini_project.model.AppUser;
import com.harsh.mini_project.model.Roadmap;
import com.harsh.mini_project.model.RoadmapStatus;
import com.harsh.mini_project.model.Topic;
import com.harsh.mini_project.repository.RoadmapRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;

@Service
public class GlobalRoadmapService {

    private final RoadmapRepository roadmapRepository;

    public GlobalRoadmapService(RoadmapRepository roadmapRepository) {
        this.roadmapRepository = roadmapRepository;
    }

    @Transactional(readOnly = true)
    public List<Roadmap> getAllPublicRoadmaps() {
        return roadmapRepository.findAllPublicCatalog();
    }

    @Transactional(readOnly = true)
    public List<Roadmap> searchPublicRoadmaps(String query, String stream, String yearTag, String weekRange) {
        List<Roadmap> all = roadmapRepository.findAllPublicCatalog();
        String q = normalize(query);
        String streamFilter = normalizeFilter(stream);
        String yearFilter = normalizeFilter(yearTag);
        String weeksFilter = normalizeFilter(weekRange);

        List<Roadmap> result = new ArrayList<>();
        for (Roadmap roadmap : all) {
            if (!streamFilter.isEmpty() && !normalize(roadmap.getStream()).equals(streamFilter)) {
                continue;
            }
            if (!yearFilter.isEmpty() && !normalize(roadmap.getYearTag()).equals(yearFilter)) {
                continue;
            }
            int weeks = resolveWeekCount(roadmap);
            if (!matchesWeekRange(weeks, weeksFilter)) {
                continue;
            }
            if (!q.isEmpty() && !matchesQuery(roadmap, q)) {
                continue;
            }
            result.add(roadmap);
        }
        return result;
    }

    public List<String> getDistinctStreams(List<Roadmap> roadmaps) {
        Set<String> streams = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        for (Roadmap r : roadmaps) {
            if (r.getStream() != null && !r.getStream().isBlank()) {
                streams.add(r.getStream().trim());
            }
        }
        return new ArrayList<>(streams);
    }

    public List<String> getDistinctYears(List<Roadmap> roadmaps) {
        Set<String> years = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        for (Roadmap r : roadmaps) {
            if (r.getYearTag() != null && !r.getYearTag().isBlank()) {
                years.add(r.getYearTag().trim());
            }
        }
        return new ArrayList<>(years);
    }

    @Transactional(readOnly = true)
    public Roadmap getPublicRoadmap(Long id) {
        Roadmap roadmap = roadmapRepository.findPublicById(id)
                .orElseThrow(() -> new IllegalArgumentException("Global roadmap not found"));
        roadmap.getTopics().sort(Comparator.comparingInt(Topic::getWeekNumber)
                .thenComparing(t -> t.getId() == null ? 0L : t.getId()));
        return roadmap;
    }

    @Transactional(readOnly = true)
    public Map<Long, Long> getClonedRoadmapIdsBySource(AppUser user) {
        if (user == null) {
            return Map.of();
        }
        Map<Long, Long> map = new HashMap<>();
        for (Roadmap r : roadmapRepository.findByUserOrderByCreatedAtDesc(user)) {
            if (r.isPublic()) {
                map.putIfAbsent(r.getId(), r.getId());
            }
            if (r.getSourceRoadmapId() != null) {
                map.putIfAbsent(r.getSourceRoadmapId(), r.getId());
            }
        }
        return map;
    }

    @Transactional
    public CloneResult cloneToUser(Long globalId, AppUser user) {
        Roadmap source = roadmapRepository.findPublicById(globalId)
                .orElseThrow(() -> new IllegalArgumentException("Global roadmap not found"));

        if (source.getUser() != null && source.getUser().getId().equals(user.getId())) {
            return new CloneResult(source, false, true);
        }

        Optional<Roadmap> existing = roadmapRepository.findFirstByUserAndSourceRoadmapId(user, source.getId());
        if (existing.isPresent()) {
            return new CloneResult(existing.get(), false, false);
        }

        Roadmap copy = new Roadmap();
        copy.setFieldName(source.getFieldName());
        copy.setLevel(source.getLevel());
        copy.setDurationMonths(source.getDurationMonths());
        copy.setStatus(RoadmapStatus.NOT_STARTED);
        copy.setProgressPercent(0.0);
        copy.setCreatedAt(LocalDateTime.now());
        copy.setUser(user);
        copy.setPublic(false);
        copy.setCatalogKey(null);
        copy.setSourceRoadmapId(source.getId());
        copy.setStream(source.getStream());
        copy.setYearTag(source.getYearTag());
        copy.setSemesterTag(source.getSemesterTag());
        copy.setCourseCode(source.getCourseCode());
        copy.setAuthorName(source.getAuthorName());
        copy.setWeekCount(resolveWeekCount(source));
        copy.setInputSignature("global-clone|" + source.getId() + "|" + normalize(source.getFieldName()));

        List<Topic> sourceTopics = new ArrayList<>(source.getTopics());
        sourceTopics.sort(Comparator.comparingInt(Topic::getWeekNumber)
                .thenComparing(t -> t.getId() == null ? 0L : t.getId()));

        for (Topic st : sourceTopics) {
            Topic topic = new Topic();
            topic.setWeekNumber(st.getWeekNumber());
            topic.setTopicName(st.getTopicName());
            topic.setMilestone(st.getMilestone());
            topic.setYoutubeLink(null);
            topic.setCompleted(false);
            topic.setLinkClickCount(0);
            topic.setExplanationViewCount(0);
            if (st.getSubtopics() != null) {
                topic.setSubtopics(new ArrayList<>(st.getSubtopics()));
            }
            copy.addTopic(topic);
        }

        Roadmap saved = roadmapRepository.save(copy);

        source.setCloneCount(source.getCloneCount() + 1);
        roadmapRepository.save(source);

        return new CloneResult(saved, true, false);
    }

    public int resolveWeekCount(Roadmap roadmap) {
        if (roadmap.getWeekCount() != null && roadmap.getWeekCount() > 0) {
            return roadmap.getWeekCount();
        }
        return (int) roadmap.getTopics().stream()
                .map(Topic::getWeekNumber)
                .distinct()
                .count();
    }

    public int resolveTopicCount(Roadmap roadmap) {
        int count = 0;
        for (Topic topic : roadmap.getTopics()) {
            if (topic.getSubtopics() != null && !topic.getSubtopics().isEmpty()) {
                count += topic.getSubtopics().size();
            } else {
                count += 1;
            }
        }
        return count;
    }

    private boolean matchesWeekRange(int weeks, String range) {
        if (range.isEmpty()) {
            return true;
        }
        return switch (range) {
            case "1-6" -> weeks >= 1 && weeks <= 6;
            case "7-10" -> weeks >= 7 && weeks <= 10;
            case "11-14" -> weeks >= 11 && weeks <= 14;
            case "15+" -> weeks >= 15;
            default -> true;
        };
    }

    private boolean matchesQuery(Roadmap roadmap, String query) {
        if (contains(roadmap.getFieldName(), query)
                || contains(roadmap.getCourseCode(), query)
                || contains(roadmap.getStream(), query)
                || contains(roadmap.getYearTag(), query)
                || contains(roadmap.getSemesterTag(), query)
                || contains(roadmap.getAuthorName(), query)) {
            return true;
        }
        for (Topic topic : roadmap.getTopics()) {
            if (contains(topic.getTopicName(), query) || contains(topic.getMilestone(), query)) {
                return true;
            }
            if (topic.getSubtopics() != null) {
                for (String sub : topic.getSubtopics()) {
                    if (contains(sub, query)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private boolean contains(String haystack, String needle) {
        return haystack != null && haystack.toLowerCase(Locale.ROOT).contains(needle);
    }

    private String normalize(String value) {
        if (value == null) {
            return "";
        }
        return value.trim().toLowerCase(Locale.ROOT);
    }

    private String normalizeFilter(String value) {
        String norm = normalize(value);
        return ("all".equals(norm)) ? "" : norm;
    }

    public record CloneResult(Roadmap roadmap, boolean newlyCreated, boolean ownedByUser) {
    }
}
