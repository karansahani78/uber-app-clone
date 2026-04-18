package com.rideshare.location_service.controller;

import com.rideshare.location_service.dto.DriverLocationRequest;
import com.rideshare.location_service.dto.NearByDriverResponse;
import com.rideshare.location_service.service.LocationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/v1/location")
public class LocationController {

    private final LocationService locationService;

    public LocationController(LocationService locationService) {
        this.locationService = locationService;
    }

    /**
     * Update driver location
     */
    @PostMapping("/update")
    public String updateLocation(@RequestBody DriverLocationRequest request) {
        locationService.updateDriverLocation(request);
        return "Driver location updated";
    }

    /**
     * Get nearby drivers
     */
    @GetMapping("/nearby")
    public List<NearByDriverResponse> getNearbyDrivers(
            @RequestParam double latitude,
            @RequestParam double longitude,
            @RequestParam(defaultValue = "5") double radiusKm
    ) {
        return locationService.getNearbyDrivers(latitude, longitude, radiusKm);
    }

    /**
     * remove driver from redis
     */
    @DeleteMapping("/driverId")
    public ResponseEntity<String> removeOfflineDrivers(@PathVariable String driverId){
        locationService.removeOfflineDrivers(driverId);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).body("Driver removed successfully");
    }
}