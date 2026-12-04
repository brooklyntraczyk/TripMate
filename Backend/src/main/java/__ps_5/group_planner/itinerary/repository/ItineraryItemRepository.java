package __ps_5.group_planner.itinerary.repository;

import __ps_5.group_planner.itinerary.entity.ItineraryItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface ItineraryItemRepository extends JpaRepository<ItineraryItem, Long> {
    List<ItineraryItem> findAllByTripIdOrderByDateAscTimeAsc(Long tripId);

    List<ItineraryItem> findAllByTripIdAndDateOrderByTimeAsc(Long tripId, LocalDate date);

    Optional<ItineraryItem> findByIdAndTripId(Long id, Long tripId);
}