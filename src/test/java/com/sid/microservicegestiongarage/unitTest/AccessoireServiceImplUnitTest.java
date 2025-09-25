package com.sid.microservicegestiongarage.unitTest;

import com.sid.microservicegestiongarage.dto.AccessoireDTO;
import com.sid.microservicegestiongarage.entity.Accessoire;
import com.sid.microservicegestiongarage.entity.Vehicule;
import com.sid.microservicegestiongarage.enums.AccessoireType;
import com.sid.microservicegestiongarage.exception.NotFoundException;
import com.sid.microservicegestiongarage.mapper.AccessoireMapper;
import com.sid.microservicegestiongarage.repository.AccessoireRepository;
import com.sid.microservicegestiongarage.repository.VehiculeRepository;
import com.sid.microservicegestiongarage.serviceImpl.AccessoireServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AccessoireServiceImplUnitTest {

    @Mock AccessoireRepository accessoireRepository;
    @Mock VehiculeRepository vehiculeRepository;
    @Mock AccessoireMapper accessoireMapper;

    @InjectMocks AccessoireServiceImpl service;

    @Test
    void createAccessoire() {
        Vehicule v = new Vehicule(); v.setId(5L);
        AccessoireDTO dto = new AccessoireDTO(null,"Boite à vitesse","Boite à vitesse", BigDecimal.valueOf(900), AccessoireType.MECHANIQUE, 5L);
        Accessoire a = new Accessoire(); a.setId(10L);

        when(vehiculeRepository.findById(5L)).thenReturn(Optional.of(v));
        when(accessoireMapper.toEntity(dto)).thenReturn(a);
        when(accessoireRepository.save(a)).thenReturn(a);
        when(accessoireMapper.toDto(a)).thenReturn(new AccessoireDTO(10L,"Boite à vitesse","Boite à vitesse", BigDecimal.valueOf(900), AccessoireType.MECHANIQUE, 5L));

        AccessoireDTO created = service.createAccessoire(dto);

        assertThat(created.id()).isEqualTo(10L);
        assertThat(a.getVehicule()).isSameAs(v);
    }

    @Test
    void listByVehiculeWhenNotFound() {
        when(accessoireRepository.findByVehiculeId(77L)).thenReturn(Collections.emptyList());
        assertThatThrownBy(() -> service.listByVehicule(77L))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void updateAccessoire() {
        Accessoire a = new Accessoire(); a.setId(1L);
        Vehicule v2 = new Vehicule(); v2.setId(22L);
        AccessoireDTO dto = new AccessoireDTO(1L,"Pareprise","Pareprise", BigDecimal.valueOf(350), AccessoireType.EXTERIEUR, 22L);

        when(accessoireRepository.findById(1L)).thenReturn(Optional.of(a));
        when(vehiculeRepository.findById(22L)).thenReturn(Optional.of(v2));
        doAnswer(inv -> { a.setName("Pareprise"); a.setDescription("Pareprise"); a.setPrice(BigDecimal.valueOf(350)); a.setAccessoireType(AccessoireType.EXTERIEUR); return null; })
                .when(accessoireMapper).updateFromDto(dto, a);
        when(accessoireMapper.toDto(a)).thenReturn(dto);

        AccessoireDTO updated = service.updateAccessoire(1L, dto);

        assertThat(a.getVehicule()).isSameAs(v2);
        assertThat(updated.accessoireType()).isEqualTo(AccessoireType.EXTERIEUR);
    }
}
