package com.rideshare.ride_service.controller;

import com.rideshare.ride_service.dto.RideRequest;
import com.rideshare.ride_service.dto.RideResponse;
import com.rideshare.ride_service.service.RideService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/v1/ride")
@Slf4j
public class RideController {

    private final RideService rideService;

    public RideController(RideService rideService) {
        this.rideService = rideService;
    }

    /**
     * 🚖 Create Ride
     */
    @PostMapping("/create")
    public ResponseEntity<RideResponse> createRide(@Valid @RequestBody RideRequest rideRequest){
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(rideService.createRide(rideRequest));
    }

    /**
     * 🎯 Assign Driver (Matching Service)
     */
    @PutMapping("/{rideId}/assign")
    public ResponseEntity<String> assignDriver(
            @PathVariable String rideId,
            @RequestParam String driverId){

        rideService.assignDriver(rideId, driverId);
        return ResponseEntity.ok("Driver assigned successfully");
    }

    /**
     * 🚗 Driver is on the way
     */
    @PutMapping("/{rideId}/arriving")
    public ResponseEntity<RideResponse> driverArriving(@PathVariable String rideId){
        return ResponseEntity.ok(rideService.driverArriving(rideId));
    }

    /**
     * ▶️ Start Ride
     */
    @PutMapping("/{rideId}/start")
    public ResponseEntity<RideResponse> startRide(@PathVariable String rideId){
        return ResponseEntity.ok(rideService.startRide(rideId));
    }

    /**
     * Complete Ride
     */
    @PutMapping("/{rideId}/complete")
    public ResponseEntity<RideResponse> completeRide(@PathVariable String rideId){
        return ResponseEntity.ok(rideService.completeRide(rideId));
    }

    /**
     * ❌ Cancel Ride
     */
    @PutMapping("/{rideId}/cancel")
    public ResponseEntity<RideResponse> cancelRide(@PathVariable String rideId){
        return ResponseEntity.ok(rideService.cancelRide(rideId));
    }

    /**
     * 🔍 Get Ride by ID
     */
    @GetMapping("/{rideId}")
    public ResponseEntity<RideResponse> getRideById(@PathVariable String rideId){
        return ResponseEntity.ok(rideService.getRideById(rideId));
    }

    /**
     * 📜 Get all rides of a rider
     */
    @GetMapping("/rider/{riderId}")
    public ResponseEntity<List<RideResponse>> getRidesByRider(@PathVariable String riderId) {
        return ResponseEntity.ok(rideService.getRidesByRider(riderId));
    }
}