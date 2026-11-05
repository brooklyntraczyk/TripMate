package __ps_5.group_planner.guide.repository;

import __ps_5.group_planner.guide.entity.Guide;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface GuideRepository extends JpaRepository<Guide, Long> {
    Optional<Guide> findByGuideUsers_Username(String username);

    boolean existsByGuideUsers_Username(String username);

    List<Guide> findByTitleContainingIgnoreCase(String title);
}