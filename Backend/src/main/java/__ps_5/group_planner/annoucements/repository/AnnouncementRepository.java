package __ps_5.group_planner.annoucements.repository;

import __ps_5.group_planner.annoucements.entity.Announcement;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AnnouncementRepository extends JpaRepository<Announcement, Long> {
}
