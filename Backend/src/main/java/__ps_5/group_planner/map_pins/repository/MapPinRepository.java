package __ps_5.group_planner.map_pins.repository;

import __ps_5.group_planner.map_pins.entity.MapPin;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MapPinRepository extends JpaRepository<MapPin, Long> {
}
