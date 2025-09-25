package com.sid.microservicegestiongarage.event;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;


@Component
public class VehiculeEventPublisherImpl implements VehiculeEventPublisher {
    private final ApplicationEventPublisher publisher;

    public VehiculeEventPublisherImpl(ApplicationEventPublisher publisher) {
        this.publisher = publisher;
    }

    @Override
    public void publish(VehiculeCreatedEventDTO event) {
        publisher.publishEvent(event);
    }
}