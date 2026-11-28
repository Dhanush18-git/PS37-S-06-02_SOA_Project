package com.ecoclean.driver.service;

import com.ecoclean.driver.dto.DriverResponse;
import com.ecoclean.driver.dto.DriverUpdateRequest;
import com.ecoclean.driver.entity.Driver;
import com.ecoclean.driver.repository.DriverRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class DriverService {

    private final DriverRepository driverRepository;

    @Autowired
    public DriverService(DriverRepository driverRepository) {
        this.driverRepository = driverRepository;
    }

    public List<DriverResponse> getAllDrivers() {
        return driverRepository.findByRoleAndStatus("DRIVER", "APPROVED")
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public DriverResponse getDriverById(Long id) {
        Driver driver = driverRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Driver not found with id: " + id));
        return mapToResponse(driver);
    }

    public DriverResponse getCurrentDriver(String email) {
        Driver driver = driverRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Driver not found with email: " + email));
        return mapToResponse(driver);
    }

    public DriverResponse updateDriver(Long id, DriverUpdateRequest request) {
        Driver driver = driverRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Driver not found with id: " + id));

        if (request.getName() != null) {
            driver.setName(request.getName());
        }
        if (request.getPhone() != null) {
            driver.setPhone(request.getPhone());
        }
        if (request.getVehicle() != null) {
            driver.setVehicle(request.getVehicle());
        }
        if (request.getVehicleId() != null) {
            driver.setVehicleId(request.getVehicleId());
        }
        if (request.getShift() != null) {
            driver.setShift(request.getShift());
        }
        if (request.getAddress() != null) {
            driver.setAddress(request.getAddress());
        }

        Driver saved = driverRepository.save(driver);
        return mapToResponse(saved);
    }

    public DriverResponse toggleActive(Long id) {
        Driver driver = driverRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Driver not found with id: " + id));

        boolean newActiveStatus = driver.getActive() == null || !driver.getActive();
        driver.setActive(newActiveStatus);

        Driver saved = driverRepository.save(driver);
        return mapToResponse(saved);
    }

    public DriverResponse softDeleteDriver(Long id) {
        Driver driver = driverRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Driver not found with id: " + id));

        driver.setActive(false);
        driver.setStatus("REJECTED");

        Driver saved = driverRepository.save(driver);
        return mapToResponse(saved);
    }

    public Map<String, Object> getStatistics() {
        List<Driver> drivers = driverRepository.findByRole("DRIVER");

        long totalDrivers = drivers.size();
        long activeDrivers = drivers.stream()
                .filter(d -> Boolean.TRUE.equals(d.getActive()))
                .count();

        long totalCompletedCollections = drivers.stream()
                .mapToLong(d -> d.getCompletedCollections() != null ? d.getCompletedCollections() : 0)
                .sum();

        double averageRating = drivers.isEmpty() ? 0.0 : drivers.stream()
                .mapToDouble(d -> d.getRating() != null ? d.getRating() : 0.0)
                .average()
                .orElse(0.0);

        averageRating = Math.round(averageRating * 100.0) / 100.0;

        Map<String, Object> stats = new HashMap<>();
        stats.put("totalDrivers", totalDrivers);
        stats.put("activeDrivers", activeDrivers);
        stats.put("totalCompletedCollections", totalCompletedCollections);
        stats.put("averageRating", averageRating);

        return stats;
    }

    public DriverResponse mapToResponse(Driver driver) {
        if (driver == null) {
            return null;
        }
        return DriverResponse.builder()
                .id(driver.getId())
                .name(driver.getName())
                .email(driver.getEmail())
                .phone(driver.getPhone())
                .role(driver.getRole())
                .status(driver.getStatus())
                .driverId(driver.getDriverId())
                .vehicle(driver.getVehicle())
                .vehicleId(driver.getVehicleId())
                .shift(driver.getShift())
                .licenseNumber(driver.getLicenseNumber())
                .address(driver.getAddress())
                .rating(driver.getRating())
                .completedCollections(driver.getCompletedCollections())
                .active(driver.getActive())
                .department(driver.getDepartment())
                .createdAt(driver.getCreatedAt())
                .build();
    }
}
