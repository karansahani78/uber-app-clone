package com.rideshare.ride_service.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
@Configuration
public class KafkaConfig {

    /**
     * Topic where ride request events are published
     * Matching service subscriber to this topic
     */
    @Bean
    public NewTopic rideRequestTopic() {
       return TopicBuilder
               .name("ride.requested")
               .partitions(3)
               .replicas(1)
               .build();
    }
    // Where matching service publishes match result
    // Ride service subscriber to this topic
    @Bean
    public NewTopic rideMatchedTopic(){
        return TopicBuilder.
                name("ride.matched")
                .partitions(3)
                .replicas(1)
                .build();
    }

}
