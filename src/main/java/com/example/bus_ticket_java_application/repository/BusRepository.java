package com.example.bus_ticket_java_application.repository;

import com.example.bus_ticket_java_application.model.entity.Bus;
import com.example.bus_ticket_java_application.model.entity.Enums;
import com.example.bus_ticket_java_application.model.entity.Location;
import com.example.bus_ticket_java_application.model.entity.Trip;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface BusRepository extends JpaRepository<Bus, Long> {

    @Query("""
        SELECT b FROM Bus b
        WHERE 
            (:keyword = '' OR
             LOWER(b.licensePlate) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
             LOWER(b.companyName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
             LOWER(b.driverName) LIKE LOWER(CONCAT('%', :keyword, '%')))
        AND
            (:type IS NULL OR b.type = :type)
    """)
    Page<Bus> filterBus(
            @Param("keyword") String keyword,
            @Param("type") Enums.BusType type,
            Pageable pageable
    );

    boolean existsByLicensePlate(String licensePlate);



    @Query("SELECT l FROM Location l ORDER BY l.name")
    List<Location> findAllLocations();



    // Sửa lỗi DISTINCT + ORDER BY aggregate function
    @Query("SELECT NEW map(r.departureLocation.id as departureLocationId, r.arrivalLocation.id as arrivalLocationId, r.departureLocation.name as departureName, r.arrivalLocation.name as arrivalName, COUNT(t.id) as tripCount) " +
            "FROM Trip t JOIN t.route r GROUP BY r.id, r.departureLocation.id, r.arrivalLocation.id, r.departureLocation.name, r.arrivalLocation.name " +
            "ORDER BY COUNT(t.id) DESC")
    List<Object> findPopularRoutes();


    @Query("""
    SELECT DISTINCT t FROM Trip t
    JOIN t.seats s
    WHERE t.route.departureLocation.id = :fromId
      AND t.route.arrivalLocation.id = :toId
      AND s.status = 'AVAILABLE'
""")
    List<Trip> findTripsByRoute(@Param("fromId") Long fromId,
                                @Param("toId") Long toId);
}
