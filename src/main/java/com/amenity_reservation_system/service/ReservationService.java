package com.amenity_reservation_system.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.amenity_reservation_system.exception.CapacityFullException;
import com.amenity_reservation_system.model.Capacity;
import com.amenity_reservation_system.model.Reservation;
import com.amenity_reservation_system.repos.CapacityRepository;
import com.amenity_reservation_system.repos.ReservationRepository;

@Service
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final CapacityRepository capacityRepository;

    public ReservationService(final ReservationRepository reservationRepository,
                            final CapacityRepository capacityRepository) {
        this.reservationRepository = reservationRepository;
        this.capacityRepository = capacityRepository;
    }

    public List<Reservation> findAll() {
        return reservationRepository.findAll();
    }

    public Reservation get(final Long id) {
        return reservationRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    public Long create(final Reservation reservation) {
        // Default capacity for unknown amenity types
        int defaultCapacity = 1;

        // Try to find defined capacity for the given amenity type
        Capacity capacityEntry = capacityRepository.findByAmenityType(reservation.getAmenityType());

        // Use the defined capacity if available, otherwise fall back to the default
        int capacity = (capacityEntry != null) ? capacityEntry.getCapacity() : defaultCapacity;

        // Count overlapping reservations
        int overlappingReservations = reservationRepository.findReservationsByAmenityTypeAndDateRange(
                reservation.getAmenityType(),
                reservation.getStartDate(),
                reservation.getEndDate()
        ).size();

        // Enforce capacity limit
        if (overlappingReservations >= capacity) {
            throw new CapacityFullException("This event's capacity is full for the selected date range.");
        }

        // Save and return reservation ID
        return reservationRepository.save(reservation).getId();
    }

    public void update(final Long id, final Reservation reservation) {
        final Reservation existingReservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        reservationRepository.save(reservation);
    }

    public void delete(final Long id) {
        reservationRepository.deleteById(id);
    }
}