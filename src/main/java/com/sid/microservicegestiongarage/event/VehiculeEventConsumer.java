package com.sid.microservicegestiongarage.event;


import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;


@Component
@Slf4j
public class VehiculeEventConsumer {
    @EventListener
    public void onVehiculeCreated(VehiculeCreatedEventDTO event) {
        log.info("[EVENT] Véhicule crée : id={}, brand={}, model={}, garageId={}", event.id(), event.brand(), event.model(), event.garageId());
    }
}