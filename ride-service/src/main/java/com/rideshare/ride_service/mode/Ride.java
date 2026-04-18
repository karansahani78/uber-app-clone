package com.rideshare.ride_service.mode;

import jakarta.persistence.*;
import jdk.jfr.Timestamp;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "rides")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Ride {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;
    // who created the ride
    @Column(nullable = false)
    private String riderId;
    // who is driving the ride
    private String driverId;
    @Column(nullable = false)
    private double pickupLatitude;
    @Column(nullable = false)
    private double pickupLongitude;
    @Column(nullable = false)
    private String pickupAddress;
    @Column(nullable = false)
    private double dropLatitude;
    @Column(nullable = false)
    private double dropLongitude;
    @Column(nullable = false)
    private String dropAddress;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RideStatus status;

    /**
     * Fair details
     */
    private double estimatedFare;
    private double actualFare;

    /**
     * Time stamps
     */
    @CreationTimestamp
    private LocalDateTime createdAt;
    @UpdateTimestamp
    private LocalDateTime updatedAt;

    private LocalDateTime startedAt;
    private LocalDateTime completedAt;
}
