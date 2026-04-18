package com.rideshare.ride_service.mode;

public enum RideStatus {
    /**
     * flow
     * REQUESTED -> MATCHED -> ACCEPTED -> DRIVER_ARRIVING ->STARTED -> COMPLETED
     * -> CANCELLED
     * 5. rider end ride
     */
    REQUESTED,
    MATCHING,
    ACCEPTED,
    DRIVER_ARRIVING,
    STARTED,
    COMPLETED,
    CANCELLED;

}
