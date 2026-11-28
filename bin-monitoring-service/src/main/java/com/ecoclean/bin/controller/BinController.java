package com.ecoclean.bin.controller;

import com.ecoclean.bin.dto.*;
import com.ecoclean.bin.service.BinService;
import com.ecoclean.bin.service.TelemetrySimulator;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/bins")
public class BinController {

    @Autowired
    private BinService binService;

    @Autowired
    private TelemetrySimulator telemetrySimulator;

    @Value("${server.port}")
    private String serverPort;

    @Value("${eureka.instance.instance-id:${spring.application.name}:${server.port}}")
    private String instanceId;

    @GetMapping("/instance-info")
    public ResponseEntity<Map<String, String>> getInstanceInfo() {
        return ResponseEntity.ok(Map.of(
            "service", "BIN-MONITORING-SERVICE",
            "port", serverPort,
            "instanceId", instanceId,
            "timestamp", java.time.Instant.now().toString()
        ));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','DRIVER')")
    public ResponseEntity<List<BinResponse>> getAllBins() {
        return ResponseEntity.ok(binService.getAllBins());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','DRIVER')")
    public ResponseEntity<BinResponse> getBinById(@PathVariable String id) {
        return ResponseEntity.ok(binService.getBinById(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<BinResponse> createBin(@Valid @RequestBody BinRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(binService.createBin(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<BinResponse> updateBin(@PathVariable String id, @Valid @RequestBody BinRequest request) {
        return ResponseEntity.ok(binService.updateBin(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteBin(@PathVariable String id) {
        binService.deleteBin(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/telemetry")
    @PreAuthorize("hasAnyRole('ADMIN','DRIVER')")
    public ResponseEntity<List<TelemetryResponse>> getTelemetryForBin(@PathVariable String id) {
        return ResponseEntity.ok(binService.getTelemetryForBin(id));
    }

    @PostMapping("/simulate-pulse")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<BinResponse>> simulatePulse() {
        telemetrySimulator.triggerTelemetryPulse();
        return ResponseEntity.ok(binService.getAllBins());
    }

    @PutMapping("/{id}/mark-for-collection")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<BinResponse> markForCollection(@PathVariable String id) {
        return ResponseEntity.ok(binService.markForCollection(id));
    }

    @PutMapping("/{id}/reset-after-collection")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<BinResponse> resetAfterCollection(@PathVariable String id) {
        return ResponseEntity.ok(binService.resetAfterCollection(id));
    }

    @GetMapping("/statistics")
    @PreAuthorize("hasAnyRole('ADMIN','DRIVER')")
    public ResponseEntity<BinStatistics> getStatistics() {
        return ResponseEntity.ok(binService.getStatistics());
    }
}
