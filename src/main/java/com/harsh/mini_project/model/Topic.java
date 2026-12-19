package com.harsh.mini_project.model;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "topics")
public class Topic {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private int weekNumber;

    @Column(length = 500)
    private String topicName;

    @Column(length = 1000)
    private String milestone;

    private String youtubeLink;

    private boolean completed;

    private Integer linkClickCount;

    private Integer explanationViewCount;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "topic_subtopics", joinColumns = @JoinColumn(name = "topic_id"))
    @Column(name = "subtopic", length = 1000)
    private List<String> subtopics = new ArrayList<>();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "roadmap_id")
    private Roadmap roadmap;

    public Long getId() {
        return id;
    }

    public int getWeekNumber() {
        return weekNumber;
    }

    public void setWeekNumber(int weekNumber) {
        this.weekNumber = weekNumber;
    }

    public String getTopicName() {
        return topicName;
    }

    public void setTopicName(String topicName) {
        this.topicName = topicName;
    }

    public String getMilestone() {
        return milestone;
    }

    public void setMilestone(String milestone) {
        this.milestone = milestone;
    }

    public String getYoutubeLink() {
        return youtubeLink;
    }

    public void setYoutubeLink(String youtubeLink) {
        this.youtubeLink = youtubeLink;
    }

    public boolean isCompleted() {
        return completed;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }

    public List<String> getSubtopics() {
        return subtopics;
    }

    public void setSubtopics(List<String> subtopics) {
        this.subtopics = subtopics;
    }

    public Roadmap getRoadmap() {
        return roadmap;
    }

    public void setRoadmap(Roadmap roadmap) {
        this.roadmap = roadmap;
    }

    public int getLinkClickCount() {
        return linkClickCount == null ? 0 : linkClickCount;
    }

    public void setLinkClickCount(int linkClickCount) {
        this.linkClickCount = linkClickCount;
    }

    public int getExplanationViewCount() {
        return explanationViewCount == null ? 0 : explanationViewCount;
    }

    public void setExplanationViewCount(int explanationViewCount) {
        this.explanationViewCount = explanationViewCount;
    }
}
