package com.amenity_reservation_system.repos;

import com.amenity_reservation_system.model.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    @Query("SELECT r FROM Reservation r WHERE r.amenityType = :amenityType AND " +
           "((r.startDate <= :endDate) AND (r.endDate >= :startDate))")
    List<Reservation> findReservationsByAmenityTypeAndDateRange(
            @Param("amenityType") String amenityType,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );
}