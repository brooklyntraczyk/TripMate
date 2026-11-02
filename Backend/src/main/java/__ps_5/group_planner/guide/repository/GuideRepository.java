package __ps_5.group_planner.guide.repository;

import __ps_5.group_planner.guide.entity.Guide;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GuideRepository extends JpaRepository<Guide, Long> {
}