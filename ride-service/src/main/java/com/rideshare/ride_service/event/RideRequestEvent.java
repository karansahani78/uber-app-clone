package com.rideshare.ride_service.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RideRequestEvent {
    /**
     * Event published to kafka when a ride request is created
     *Matching service will consume this event to find the nearest driver
     * Topic : ride.requested
     */
    private String riderId;
    private String rideId;
   // pickup
    private double pickupLatitude;
    private double pickupLongitude;
    private String pickupAddress;
   // DROP
    private double dropLatitude;
    private double dropLongitude;
    private String dropAddress;

}
