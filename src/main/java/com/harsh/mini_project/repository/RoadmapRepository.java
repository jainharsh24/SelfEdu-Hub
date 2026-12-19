package com.harsh.mini_project.repository;

import com.harsh.mini_project.model.AppUser;
import com.harsh.mini_project.model.Roadmap;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface RoadmapRepository extends JpaRepository<Roadmap, Long> {
    List<Roadmap> findByUserOrderByCreatedAtDesc(AppUser user);
    Optional<Roadmap> findByIdAndUser(Long id, AppUser user);
    Optional<Roadmap> findFirstByUserAndInputSignature(AppUser user, String inputSignature);

    @Query("SELECT r FROM Roadmap r WHERE r.isPublic = true AND r.user IS NULL AND r.catalogKey IS NOT NULL ORDER BY r.yearTag ASC, r.semesterTag ASC, r.fieldName ASC")
    List<Roadmap> findAllPublicCatalog();

    Optional<Roadmap> findByCatalogKey(String catalogKey);
    Optional<Roadmap> findFirstByUserAndSourceRoadmapId(AppUser user, Long sourceRoadmapId);

    @Query("SELECT r FROM Roadmap r WHERE r.id = :id AND r.isPublic = true AND r.user IS NULL AND r.catalogKey IS NOT NULL")
    Optional<Roadmap> findPublicById(@Param("id") Long id);
}
