package com.amenity_reservation_system.repos;

import org.springframework.data.jpa.repository.JpaRepository;

import com.amenity_reservation_system.model.Capacity;

public interface CapacityRepository extends JpaRepository<Capacity, Long> {

	Capacity findByAmenityType(String amenityType);
}
