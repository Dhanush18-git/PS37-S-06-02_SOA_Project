package com.ecoclean.driver;

import com.ecoclean.driver.dto.DriverResponse;
import com.ecoclean.driver.dto.DriverUpdateRequest;
import com.ecoclean.driver.entity.Driver;
import com.ecoclean.driver.repository.DriverRepository;
import com.ecoclean.driver.service.DriverService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DriverServiceTest {

    @Mock
    private DriverRepository driverRepository;

    @InjectMocks
    private DriverService driverService;

    private Driver sampleDriver;

    @BeforeEach
    void setUp() {
        sampleDriver = Driver.builder()
                .id(1L)
                .name("John Doe")
                .email("john.doe@ecoclean.com")
                .passwordHash("hashedpassword")
                .role("DRIVER")
                .phone("1234567890")
                .driverId("DRV-001")
                .vehicle("Compactor Truck")
                .vehicleId("TRK-101")
                .shift("Morning")
                .licenseNumber("LIC-12345")
                .address("123 Eco Street")
                .status("APPROVED")
                .rating(4.8)
                .completedCollections(25)
                .active(true)
                .department("Waste Operations")
                .createdAt(LocalDateTime.now())
                .build();
    }

    @Test
    @DisplayName("getAllDrivers should return all approved drivers")
    void testGetAllDrivers() {
        Driver driver2 = Driver.builder()
                .id(2L)
                .name("Jane Smith")
                .email("jane.smith@ecoclean.com")
                .role("DRIVER")
                .status("APPROVED")
                .active(true)
                .build();

        when(driverRepository.findByRoleAndStatus("DRIVER", "APPROVED"))
                .thenReturn(Arrays.asList(sampleDriver, driver2));

        List<DriverResponse> result = driverService.getAllDrivers();

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("John Doe", result.get(0).getName());
        assertEquals("Jane Smith", result.get(1).getName());
        verify(driverRepository, times(1)).findByRoleAndStatus("DRIVER", "APPROVED");
    }

    @Test
    @DisplayName("getDriverById should return driver response when found")
    void testGetDriverById_Found() {
        when(driverRepository.findById(1L)).thenReturn(Optional.of(sampleDriver));

        DriverResponse response = driverService.getDriverById(1L);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("John Doe", response.getName());
        assertEquals("john.doe@ecoclean.com", response.getEmail());
        assertEquals("DRV-001", response.getDriverId());
        assertEquals("Compactor Truck", response.getVehicle());
        verify(driverRepository, times(1)).findById(1L);
    }

    @Test
    @DisplayName("getDriverById should throw 404 ResponseStatusException when not found")
    void testGetDriverById_NotFound() {
        when(driverRepository.findById(99L)).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> driverService.getDriverById(99L)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        assertTrue(exception.getReason().contains("Driver not found with id: 99"));
        verify(driverRepository, times(1)).findById(99L);
    }

    @Test
    @DisplayName("getCurrentDriver should return driver when found by email")
    void testGetCurrentDriver_Found() {
        when(driverRepository.findByEmail("john.doe@ecoclean.com")).thenReturn(Optional.of(sampleDriver));

        DriverResponse response = driverService.getCurrentDriver("john.doe@ecoclean.com");

        assertNotNull(response);
        assertEquals("john.doe@ecoclean.com", response.getEmail());
        verify(driverRepository, times(1)).findByEmail("john.doe@ecoclean.com");
    }

    @Test
    @DisplayName("updateDriver should update driver fields and return updated response")
    void testUpdateDriver_Success() {
        when(driverRepository.findById(1L)).thenReturn(Optional.of(sampleDriver));
        when(driverRepository.save(any(Driver.class))).thenAnswer(invocation -> invocation.getArgument(0));

        DriverUpdateRequest updateRequest = new DriverUpdateRequest(
                "John Updated",
                "9876543210",
                "Electric Van",
                "VAN-202",
                "Evening",
                "456 Clean Ave"
        );

        DriverResponse response = driverService.updateDriver(1L, updateRequest);

        assertNotNull(response);
        assertEquals("John Updated", response.getName());
        assertEquals("9876543210", response.getPhone());
        assertEquals("Electric Van", response.getVehicle());
        assertEquals("VAN-202", response.getVehicleId());
        assertEquals("Evening", response.getShift());
        assertEquals("456 Clean Ave", response.getAddress());
        verify(driverRepository, times(1)).save(sampleDriver);
    }

    @Test
    @DisplayName("toggleActive should toggle active status")
    void testToggleActive() {
        sampleDriver.setActive(true);
        when(driverRepository.findById(1L)).thenReturn(Optional.of(sampleDriver));
        when(driverRepository.save(any(Driver.class))).thenAnswer(invocation -> invocation.getArgument(0));

        DriverResponse response = driverService.toggleActive(1L);

        assertNotNull(response);
        assertFalse(response.getActive());

        // Toggle again
        DriverResponse response2 = driverService.toggleActive(1L);
        assertTrue(response2.getActive());
    }

    @Test
    @DisplayName("softDeleteDriver should set active to false and status to REJECTED")
    void testSoftDeleteDriver() {
        when(driverRepository.findById(1L)).thenReturn(Optional.of(sampleDriver));
        when(driverRepository.save(any(Driver.class))).thenAnswer(invocation -> invocation.getArgument(0));

        DriverResponse response = driverService.softDeleteDriver(1L);

        assertNotNull(response);
        assertFalse(response.getActive());
        assertEquals("REJECTED", response.getStatus());
        verify(driverRepository, times(1)).save(sampleDriver);
    }

    @Test
    @DisplayName("getStatistics should return accurate statistics for drivers")
    void testGetStatistics() {
        Driver driver2 = Driver.builder()
                .id(2L)
                .name("Jane Smith")
                .role("DRIVER")
                .status("APPROVED")
                .rating(4.2)
                .completedCollections(15)
                .active(false)
                .build();

        when(driverRepository.findByRole("DRIVER")).thenReturn(Arrays.asList(sampleDriver, driver2));

        Map<String, Object> stats = driverService.getStatistics();

        assertNotNull(stats);
        assertEquals(2L, stats.get("totalDrivers"));
        assertEquals(1L, stats.get("activeDrivers"));
        assertEquals(40L, stats.get("totalCompletedCollections"));
        assertEquals(4.5, stats.get("averageRating"));
    }
}
