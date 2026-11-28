package com.ecoclean.driver.repository;

import com.ecoclean.driver.entity.Driver;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DriverRepository extends JpaRepository<Driver, Long> {

    Optional<Driver> findByEmail(String email);

    List<Driver> findByRole(String role);

    List<Driver> findByRoleAndStatus(String role, String status);

    Optional<Driver> findByDriverId(String driverId);

    boolean existsByEmail(String email);

    List<Driver> findByRoleAndActive(String role, Boolean active);
}
