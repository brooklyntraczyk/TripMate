package __ps_5.group_planner.guide.repository;

import __ps_5.group_planner.guide.entity.Guide;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface GuideRepository extends JpaRepository<Guide, Long> {
    List<Guide> findByGuideUsers_Username(String username);

    List<Guide> findByTitleContainingIgnoreCase(String title);
}