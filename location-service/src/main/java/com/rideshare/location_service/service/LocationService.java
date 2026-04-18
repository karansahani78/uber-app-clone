package com.rideshare.location_service.service;

import com.rideshare.location_service.dto.DriverLocationRequest;
import com.rideshare.location_service.dto.NearByDriverResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.geo.*;
import org.springframework.data.redis.connection.RedisGeoCommands;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

@Service
@Slf4j
public class LocationService {

    /**
     * Redis key where all driver locations are stored.
     * Think of this as a "geo index" bucket.
     */
    private static final String KEY = "drivers:locations";

    /**
     * RedisTemplate is used to interact with Redis.
     * Here we are specifically using GEO operations.
     */
    private final RedisTemplate<String, String> redisTemplate;

    public LocationService(RedisTemplate<String, String> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    /**
     * 🚗 Update driver location
     *
     * Called frequently (every few seconds) by driver apps.
     *
     * Internally maps to Redis command:
     * GEOADD key longitude latitude member
     *
     * IMPORTANT:
     * - Redis expects (longitude, latitude) → NOT (lat, lng)
     * - Each update overwrites previous location automatically
     */
    public void updateDriverLocation(DriverLocationRequest req) {

        redisTemplate.opsForGeo().add(
                KEY,
                new Point(req.getLongitude(), req.getLatitude()), // ⚠️ order matters
                req.getDriverId()
        );

        // debug level → avoids log flooding in production
        log.debug("Updated location for driver {}", req.getDriverId());
    }


    /**
     * 📍 Find nearby drivers
     *
     * Called by Matching Service when a user requests a ride.
     *
     * Steps:
     * 1. Define search area (center + radius)
     * 2. Ask Redis to return nearby drivers
     * 3. Redis calculates distance internally
     * 4. Convert result → response DTO
     *
     * Internally maps to:
     * GEORADIUS key longitude latitude radius KM
     */
    public List<NearByDriverResponse> getNearbyDrivers(double lat, double lng, double radiusKm) {

        // Step 1: Define circular search area
        Circle searchArea = new Circle(
                new Point(lng, lat), // ⚠️ longitude first
                new Distance(radiusKm, Metrics.KILOMETERS)
        );

        // Step 2: Query Redis GEO index
        GeoResults<RedisGeoCommands.GeoLocation<String>> results =
                redisTemplate.opsForGeo().radius(
                        KEY,
                        searchArea,
                        RedisGeoCommands.GeoRadiusCommandArgs.newGeoRadiusArgs()
                                .includeCoordinates() // include lat/lng in result
                                .includeDistance()    // include distance from center
                                .sortAscending()      // nearest drivers first
                                .limit(10)            // return only top 10 drivers
                );

        // Step 3: Handle edge case (no drivers found)
        if (results == null) return Collections.emptyList();

        // Step 4: Convert Redis response → API response DTO
        return results.getContent().stream()
                .map(r -> {
                    // Extract driver info from Redis result
                    RedisGeoCommands.GeoLocation<String> geo = r.getContent();

                    return new NearByDriverResponse(
                            geo.getName(),                 // driverId
                            geo.getPoint().getY(),         // latitude
                            geo.getPoint().getX(),         // longitude
                            r.getDistance().getValue()     // distance in KM
                    );
                })
                .toList();
    }
    /**
     * remove offline drivers from  redis
     */
    public void removeOfflineDrivers(String driverId){
        log.info("removing driver from redis {}",driverId);
        redisTemplate.opsForGeo().remove(KEY,driverId);
    }
}