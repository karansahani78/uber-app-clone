package com.rideshare.ride_service.service;

import com.rideshare.ride_service.dto.RideRequest;
import com.rideshare.ride_service.dto.RideResponse;
import com.rideshare.ride_service.event.RideRequestEvent;
import com.rideshare.ride_service.mode.Ride;
import com.rideshare.ride_service.mode.RideStatus;
import com.rideshare.ride_service.repository.RIdeRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
public class RideService {
    private final KafkaTemplate<String, RideRequestEvent> kafkaTemplate;
    private final RIdeRepository rideRepository;
    private final String RIDE_REQUESTED_TOPIC = "ride.requested";
    public RideService(KafkaTemplate<String, RideRequestEvent> kafkaTemplate, RIdeRepository rideRepository) {
        this.kafkaTemplate = kafkaTemplate;
        this.rideRepository = rideRepository;
    }

    public RideResponse createRide(RideRequest rideRequest){
        log.info("new ride request from rider: {}", rideRequest.getRiderId());
        Ride ride = Ride.builder()
                .riderId(rideRequest.getRiderId())
                .pickupLatitude(rideRequest.getPickupLatitude())
                .pickupLongitude(rideRequest.getPickupLongitude())
                .pickupAddress(rideRequest.getPickupAddress())
                .dropLatitude(rideRequest.getDropLatitude())
                .dropLongitude(rideRequest.getDropLongitude())
                .dropAddress(rideRequest.getDropAddress())
                .status(RideStatus.REQUESTED)
                .estimatedFare(CalculateEstimatedFare(rideRequest))
                .build();

        Ride savedRide = rideRepository.save(ride);
        /**
         * step: 2 publish event to the kafka
         * mathcing service will consume this and find the nearest driver
         */
        log.info("ride request published to kafka so that matching service can find the nearest driver");
        RideRequestEvent rideRequestEvent = new RideRequestEvent(
                savedRide.getId(),
                savedRide.getRiderId(),
                savedRide.getPickupLatitude(),
                savedRide.getPickupLongitude(),
                savedRide.getPickupAddress(),
                savedRide.getDropLatitude(),
                savedRide.getDropLongitude(),
                savedRide.getDropAddress()
        );
        kafkaTemplate.send(RIDE_REQUESTED_TOPIC, String.valueOf(savedRide.getId()), rideRequestEvent);
        log.info("ride request published to kafka for ride id: {}", savedRide.getId());

        // Update Status to matching
        savedRide.setStatus(RideStatus.MATCHING);
        rideRepository.save(savedRide);

        return mapToResponse(savedRide);
    }
    /**
     * assigned driver to the ride
     *
     */
     public void assignDriver(String rideId, String driverId){
         Ride ride = rideRepository.findById(rideId).orElseThrow(()->new RuntimeException("ride not found for the given id " + rideId));
         ride.setDriverId(driverId);
         ride.setStatus(RideStatus.ACCEPTED);
         rideRepository.save(ride);
     }
     // start ride status
public RideResponse startRide(String rideId) {
    Ride ride = rideRepository.findById(rideId).orElseThrow(() -> new RuntimeException("ride not found for the given id " + rideId));
    if (ride.getStatus() != RideStatus.ACCEPTED) {
        throw new RuntimeException("ride is not accepted");
    }
    ride.setStatus(RideStatus.STARTED);
    ride.setStartedAt(LocalDateTime.now());
    rideRepository.save(ride);
    return mapToResponse(ride);//
}
// cancel ride status
    public RideResponse cancelRide(String rideId) {
         Ride ride = rideRepository.findById(rideId).orElseThrow(() -> new RuntimeException("ride not found for the given id " + rideId));
         ride.setStatus(RideStatus.CANCELLED);
         rideRepository.save(ride);
         return mapToResponse(ride);
    }

    // get ride by id
    public RideResponse getRideById(String rideId) {
         return mapToResponse(rideRepository.findById(rideId).orElseThrow(() -> new RuntimeException("ride not found for the given id " + rideId)));
    }
    // get ride by rider
    public List<RideResponse> getRidesByRider(String riderId) {
         return rideRepository.findByRiderIdOrderByCreatedAtDesc(riderId)
                 .stream()
                 .map(this::mapToResponse)
                 .collect(Collectors.toList());
    }
    public RideResponse completeRide(String rideId) {
        Ride ride = rideRepository.findById(rideId)
                .orElseThrow(() -> new RuntimeException("ride not found"));

        if (ride.getStatus() != RideStatus.STARTED) {
            throw new RuntimeException("ride not started");
        }

        ride.setStatus(RideStatus.COMPLETED);
        ride.setCompletedAt(LocalDateTime.now());
        ride.setActualFare(ride.getEstimatedFare());

        return mapToResponse(rideRepository.save(ride));
    }
    public RideResponse driverArriving(String rideId) {

        Ride ride = rideRepository.findById(rideId)
                .orElseThrow(() -> new RuntimeException("ride not found"));

        //  validate transition
        if (ride.getStatus() != RideStatus.ACCEPTED) {
            throw new RuntimeException("Ride must be ACCEPTED before DRIVER_ARRIVING");
        }

        ride.setStatus(RideStatus.DRIVER_ARRIVING);

        return mapToResponse(rideRepository.save(ride));
    }
    private RideResponse mapToResponse(Ride ride){
        RideResponse res = new RideResponse();

        res.setId(ride.getId());
        res.setRiderId(ride.getRiderId());
        res.setDriverId(ride.getDriverId());

        res.setPickupLatitude(ride.getPickupLatitude());
        res.setPickupLongitude(ride.getPickupLongitude());
        res.setPickupAddress(ride.getPickupAddress());

        res.setDropLatitude(ride.getDropLatitude());
        res.setDropLongitude(ride.getDropLongitude());
        res.setDropAddress(ride.getDropAddress());

        res.setStatus(ride.getStatus());

        res.setEstimatedFare(ride.getEstimatedFare());
        res.setActualFare(ride.getActualFare());

        res.setCreatedAt(ride.getCreatedAt());
        res.setUpdatedAt(ride.getUpdatedAt());
        res.setStartedAt(ride.getStartedAt());
        res.setCompletedAt(ride.getCompletedAt());

        return res;
    }

    private double CalculateEstimatedFare(RideRequest rideRequest){
         // simplified haversine distance calculation
        double lat1= Math.toRadians(rideRequest.getPickupLatitude());
        double lat2  = Math.toRadians(rideRequest.getDropLatitude());

        double lon1 = Math.toRadians(rideRequest.getPickupLongitude());
        double lon2 = Math.toRadians(rideRequest.getDropLongitude());

        double latDistance = lat2 - lat1;
        double lonDistance = lon2 - lon1;
        double a = Math.pow(Math.sin(latDistance / 2), 2)
                + Math.cos(lat1) * Math.cos(lat2)
                * Math.pow(Math.sin(lonDistance / 2), 2);
        double c = 2 * Math.asin(Math.sqrt(a));
        double distanceKm = 6367 * c;
        // base fare 50Rs + 12Rs per km
        double fare = 50 + (distanceKm * 12);
        return Math.round(fare * 100.0) / 100.0;
    }


}
