package com.sid.microservicegestiongarage.eventIntegrationTest;

import com.sid.microservicegestiongarage.dto.GarageDTO;
import com.sid.microservicegestiongarage.dto.VehiculeDTO;
import com.sid.microservicegestiongarage.entity.OpeningTime;
import com.sid.microservicegestiongarage.enums.CarburantType;
import com.sid.microservicegestiongarage.enums.VehiculeType;
import com.sid.microservicegestiongarage.event.VehiculeCreatedEventDTO;
import com.sid.microservicegestiongarage.event.VehiculeEventConsumer;
import com.sid.microservicegestiongarage.service.GarageService;
import com.sid.microservicegestiongarage.service.VehiculeService;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;
import java.util.Set;

import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;

@SpringBootTest
@Transactional
class VehicleEventFlowTest {

    @Autowired
    GarageService garageService;
    @Autowired
    VehiculeService vehiculeService;
    @MockitoSpyBean
    VehiculeEventConsumer consumer;

    @Test
    void publishesAndConsumesVehiculeCreatedEvent() {
        List<OpeningTime> horaires = List.of(
                OpeningTime.builder()
                        .dayOfWeek(DayOfWeek.MONDAY)
                        .startTime(LocalTime.of(9, 0))
                        .endTime(LocalTime.of(18, 0))
                        .build()
        );

        Set<VehiculeType> supportedTypes = Set.of(VehiculeType.CITADINE);

        GarageDTO dto = new GarageDTO(
                null,
                "GarageSidiMaarouf",
                "Casa",
                "Casa-Sidi Maarouf",
                "0600617908",
                "zakaria.elhanid@gmail.com",
                horaires,
                supportedTypes
        );
        VehiculeDTO vehiculeMegane = new VehiculeDTO(
                null,
                "Renault",
                "Megane",
                2020,
                CarburantType.DIESEL,
                VehiculeType.CITADINE,
                1L
        );

        var gid = garageService.createGarage(dto).id();

        vehiculeService.addToGarage(gid, vehiculeMegane);

        verify(consumer, timeout(500))
                .onVehiculeCreated(ArgumentMatchers.any(VehiculeCreatedEventDTO.class));
    }
}
