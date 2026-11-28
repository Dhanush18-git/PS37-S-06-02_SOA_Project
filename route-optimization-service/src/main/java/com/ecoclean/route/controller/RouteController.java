package com.ecoclean.route.controller;

import com.ecoclean.route.dto.OptimizeRouteRequest;
import com.ecoclean.route.dto.RouteResponse;
import com.ecoclean.route.service.RouteOptimizationService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/routes")
public class RouteController {

    @Autowired
    private RouteOptimizationService routeService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','DRIVER')")
    public ResponseEntity<List<RouteResponse>> getAllRoutes() {
        return ResponseEntity.ok(routeService.getAllRoutes());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','DRIVER')")
    public ResponseEntity<RouteResponse> getRouteById(@PathVariable("id") String id) {
        return ResponseEntity.ok(routeService.getRouteById(id));
    }

    @PostMapping("/optimize")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<RouteResponse> optimizeRoute(@Valid @RequestBody OptimizeRouteRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(routeService.optimizeRoute(request));
    }

    @PutMapping("/{id}/start")
    @PreAuthorize("hasAnyRole('ADMIN','DRIVER')")
    public ResponseEntity<RouteResponse> startRoute(@PathVariable("id") String id) {
        return ResponseEntity.ok(routeService.updateRouteStatus(id, "In-Progress"));
    }

    @PutMapping("/{id}/pause")
    @PreAuthorize("hasAnyRole('ADMIN','DRIVER')")
    public ResponseEntity<RouteResponse> pauseRoute(@PathVariable("id") String id) {
        return ResponseEntity.ok(routeService.updateRouteStatus(id, "Paused"));
    }

    @PutMapping("/{id}/complete")
    @PreAuthorize("hasAnyRole('ADMIN','DRIVER')")
    public ResponseEntity<RouteResponse> completeRoute(@PathVariable("id") String id) {
        return ResponseEntity.ok(routeService.updateRouteStatus(id, "Completed"));
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN','DRIVER')")
    public ResponseEntity<RouteResponse> updateStatus(@PathVariable("id") String id, @RequestParam("status") String status) {
        return ResponseEntity.ok(routeService.updateRouteStatus(id, status));
    }

    @PutMapping("/{id}/stops/{stopNumber}/status")
    @PreAuthorize("hasAnyRole('ADMIN','DRIVER')")
    public ResponseEntity<RouteResponse> updateStopStatus(
            @PathVariable("id") String id,
            @PathVariable("stopNumber") Integer stopNumber,
            @RequestParam("status") String status) {
        return ResponseEntity.ok(routeService.updateStopStatus(id, stopNumber, status));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteRoute(@PathVariable("id") String id) {
        routeService.deleteRoute(id);
        return ResponseEntity.noContent().build();
    }
}
