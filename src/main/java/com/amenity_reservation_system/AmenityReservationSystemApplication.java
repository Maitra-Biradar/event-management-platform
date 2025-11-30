package com.amenity_reservation_system;

import java.util.HashMap;
import java.util.Map;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import com.amenity_reservation_system.model.Capacity;
import com.amenity_reservation_system.model.User;
import com.amenity_reservation_system.repos.CapacityRepository;
import com.amenity_reservation_system.repos.UserRepository;

@SpringBootApplication
public class AmenityReservationSystemApplication {


  public static void main(String[] args) {
    SpringApplication.run(AmenityReservationSystemApplication.class, args);
  }

  @Bean
  public CommandLineRunner loadData(
      UserRepository userRepository,
      CapacityRepository capacityRepository) {
      return (args) -> {
          // Only insert admin user if not exists
          if (userRepository.findUserByUsername("admin") == null) {
              userRepository.save(
                  new User("admin", "admin", bCryptPasswordEncoder().encode("admin")));
          }

          // Only insert capacities if they don't exist
      };
  }
  @Bean
  public BCryptPasswordEncoder bCryptPasswordEncoder() {
    return new BCryptPasswordEncoder();
  }
}
