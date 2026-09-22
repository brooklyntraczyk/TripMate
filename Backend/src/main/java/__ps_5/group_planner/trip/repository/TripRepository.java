package __ps_5.group_planner.trip.repository;

import __ps_5.group_planner.trip.entity.Trip;
import org.springframework.data.jpa.repository.JpaRepository;

// Trip repository

public interface TripRepository extends JpaRepository<Trip, Long> {
}
