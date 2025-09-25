package com.sid.microservicegestiongarage.event;

public interface VehiculeEventPublisher {
    void publish(VehiculeCreatedEventDTO event);
}
