package __ps_5.group_planner.map_pins.repository;

import __ps_5.group_planner.map_pins.entity.MapPin;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface MapPinRepository extends JpaRepository<MapPin, Long> {
    @Query(value = "SELECT * FROM map_pin p " +
            "WHERE (" +
                "3959 * acos(cos(radians(:latitude)) * cos(radians(p.latitude)) * " + // Note: earths radius here is 3959, so we need to scale it
                "cos(radians(p.longitude) - radians(:longitude)) + " + // grabs dot product of 2 3D coords
                "sin(radians(:latitude)) * sin(radians(p.latitude)))" +
            ") <= :distanceInMiles",
            nativeQuery = true)
    List<MapPin> findPinsWithinRadius(
            @Param("latitude") double latitude, // params link to native sql variables
            @Param("longitude") double longitude,
            @Param("distanceInMiles") double distanceInMiles
    );

    @Query(value = "SELECT * FROM map_pin p " +
            "WHERE p.category = :category AND (" + // added category filter
            "3959 * acos(cos(radians(:latitude)) * cos(radians(p.latitude)) * " +
            "cos(radians(p.longitude) - radians(:longitude)) + " +
            "sin(radians(:latitude)) * sin(radians(p.latitude)))" +
            ") <= :distanceInMiles",
            nativeQuery = true)
    List<MapPin> findPinsWithinRadiusAndCategory(
            @Param("latitude") double latitude,
            @Param("longitude") double longitude,
            @Param("distanceInMiles") double distanceInMiles,
            @Param("category") String category
    );

    @Query("SELECT p FROM MapPin p WHERE p.creator.id = :guideId")
    List<MapPin> findByCreatorId(@Param("guideId") Long guideId);
}
