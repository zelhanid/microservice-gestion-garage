package com.sid.microservicegestiongarage.service;

import com.sid.microservicegestiongarage.dto.GarageDTO;
import com.sid.microservicegestiongarage.enums.VehiculeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.List;


public interface GarageService {

    GarageDTO createGarage(GarageDTO dto);
    GarageDTO updateGarage(Long id, GarageDTO dto);
    void deleteGarage(Long id);
    GarageDTO getGarageById(Long id);
    Page<GarageDTO> getAllGarages(Pageable pageable);
    List<GarageDTO> searchByAccessoryAvailability(String accessoryName);
    Page<GarageDTO> searchBySupportedType(VehiculeType type, Pageable pageable);



}
