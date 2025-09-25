package com.sid.microservicegestiongarage.unitTest;

import com.sid.microservicegestiongarage.dto.GarageDTO;
import com.sid.microservicegestiongarage.entity.Garage;
import com.sid.microservicegestiongarage.enums.VehiculeType;
import com.sid.microservicegestiongarage.exception.NotFoundException;
import com.sid.microservicegestiongarage.mapper.GarageMapper;
import com.sid.microservicegestiongarage.repository.AccessoireRepository;
import com.sid.microservicegestiongarage.repository.GarageRepository;
import com.sid.microservicegestiongarage.serviceImpl.GarageServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GarageServiceImplUnitTest {

    @Mock GarageRepository garageRepository;
    @Mock AccessoireRepository accessoireRepository;
    @Mock GarageMapper garageMapper;

    @InjectMocks GarageServiceImpl service;

    @Test
    void getGarageById() {
        Garage g = new Garage(); g.setId(1L); g.setName("G1");
        when(garageRepository.findById(1L)).thenReturn(Optional.of(g));
        when(garageMapper.toDto(g)).thenReturn(new GarageDTO(1L,"G1","Casa","Casa-SidiMaarouf","+2126006170908",
                "zakaria.elhanid@renault.ma", List.of(), Set.of()));

        GarageDTO dto = service.getGarageById(1L);

        assertThat(dto.id()).isEqualTo(1L);
        assertThat(dto.name()).isEqualTo("G1");
    }

    @Test
    void getGarageByIdWhenNotfound() {
        when(garageRepository.findById(9L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.getGarageById(9L))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void searchBySupportedType() {
        Pageable p = PageRequest.of(0,10);
        when(garageRepository.searchBySupportedType(VehiculeType.SUV, p))
                .thenReturn(Page.empty(p));
        assertThatThrownBy(() -> service.searchBySupportedType(VehiculeType.SUV, p))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void searchByAccessoryAvailability() {
        Garage g = new Garage(); g.setId(7L); g.setName("G7");
        when(accessoireRepository.findGaragesHavingAccessory("GPS")).thenReturn(List.of(g));
        when(garageMapper.toDto(g)).thenReturn(new GarageDTO(7L,"G7","Casa","Casa-SidiMaarouf","+2126006170908",
                "zakaria.elhanid@renault.ma", List.of(), Set.of()));

        List<GarageDTO> list = service.searchByAccessoryAvailability("GPS");

        assertThat(list).hasSize(1);
        assertThat(list.get(0).id()).isEqualTo(7L);
    }
}
