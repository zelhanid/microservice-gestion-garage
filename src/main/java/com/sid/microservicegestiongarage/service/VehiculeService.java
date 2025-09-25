package com.sid.microservicegestiongarage.service;

import com.sid.microservicegestiongarage.dto.VehiculeDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
public interface VehiculeService {

    VehiculeDTO addToGarage(Long garageId, VehiculeDTO dto);
    VehiculeDTO updateVehicule(Long id, VehiculeDTO dto);
    void deleteVehicule(Long id);
    Page<VehiculeDTO> listByGarageId(Long garageId, Pageable pageable);
    Page<VehiculeDTO> listByModel(String model, Pageable pageable);
}
