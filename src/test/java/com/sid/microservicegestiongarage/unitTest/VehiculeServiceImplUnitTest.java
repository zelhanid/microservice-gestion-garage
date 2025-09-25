package com.sid.microservicegestiongarage.unitTest;

import com.sid.microservicegestiongarage.dto.VehiculeDTO;
import com.sid.microservicegestiongarage.entity.Garage;
import com.sid.microservicegestiongarage.entity.Vehicule;
import com.sid.microservicegestiongarage.enums.CarburantType;
import com.sid.microservicegestiongarage.enums.VehiculeType;
import com.sid.microservicegestiongarage.event.VehiculeCreatedEventDTO;
import com.sid.microservicegestiongarage.event.VehiculeEventPublisher;
import com.sid.microservicegestiongarage.exception.CapacityExceededException;
import com.sid.microservicegestiongarage.exception.NotFoundException;
import com.sid.microservicegestiongarage.mapper.VehiculeMapper;
import com.sid.microservicegestiongarage.repository.GarageRepository;
import com.sid.microservicegestiongarage.repository.VehiculeRepository;
import com.sid.microservicegestiongarage.serviceImpl.VehiculeServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VehiculeServiceImplUnitTest {

    @Mock
    VehiculeRepository vehiculeRepository;
    @Mock
    GarageRepository garageRepository;
    @Mock
    VehiculeMapper vehiculeMapper;
    @Mock
    VehiculeEventPublisher publisher;

    @InjectMocks
    VehiculeServiceImpl service;

    @Test
    void addToGarage() {
        Garage g = new Garage();
        g.setId(1L);
        VehiculeDTO dto = new VehiculeDTO(null, "Renault", "Clio", 2022, CarburantType.ESSENCE, VehiculeType.CITADINE, 1L);
        Vehicule entity = new Vehicule();
        entity.setId(11L);
        entity.setBrand("Renault");
        entity.setModel("Clio");
        entity.setGarage(g);

        when(garageRepository.findById(1L)).thenReturn(Optional.of(g));
        when(vehiculeRepository.countByGarageId(1L)).thenReturn(0L);
        when(vehiculeMapper.toEntity(dto)).thenReturn(entity);
        when(vehiculeRepository.save(entity)).thenReturn(entity);
        when(vehiculeMapper.toDto(entity)).thenReturn(new VehiculeDTO(11L, "Renault", "Clio", 2022, CarburantType.ESSENCE, VehiculeType.CITADINE, 1L));

        VehiculeDTO saved = service.addToGarage(1L, dto);

        assertThat(saved.id()).isEqualTo(11L);
        verify(publisher).publish(ArgumentMatchers.any(VehiculeCreatedEventDTO.class));
    }

    @Test
    void addToGarageWhenCapacityExceeded() {
        Garage g = new Garage();
        g.setId(1L);
        when(garageRepository.findById(1L)).thenReturn(Optional.of(g));
        when(vehiculeRepository.countByGarageId(1L)).thenReturn(50L);

        assertThatThrownBy(() -> service.addToGarage(1L, new VehiculeDTO(null, "R", "M", 2020, CarburantType.ESSENCE, VehiculeType.CITADINE, 1L))).isInstanceOf(CapacityExceededException.class);

        verifyNoInteractions(publisher);
    }

    @Test
    void addToGarageWhenNotFound() {
        when(garageRepository.findById(99L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.addToGarage(99L, new VehiculeDTO(null, "R", "M", 2020, CarburantType.ESSENCE, VehiculeType.CITADINE, 99L))).isInstanceOf(NotFoundException.class);
    }

    @Test
    void listByModel() {
        when(vehiculeRepository.findByModelIgnoreCase(eq("Clio"), any())).thenReturn(Page.empty());

        var page = service.listByModel("Clio", PageRequest.of(0, 10));
        assertThat(page.getTotalElements()).isZero();
    }
}
