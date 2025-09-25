package com.sid.microservicegestiongarage.serviceImpl;

import com.sid.microservicegestiongarage.dto.VehiculeDTO;
import com.sid.microservicegestiongarage.entity.Garage;
import com.sid.microservicegestiongarage.entity.Vehicule;
import com.sid.microservicegestiongarage.event.VehiculeCreatedEventDTO;
import com.sid.microservicegestiongarage.event.VehiculeEventPublisher;
import com.sid.microservicegestiongarage.exception.CapacityExceededException;
import com.sid.microservicegestiongarage.exception.NotFoundException;
import com.sid.microservicegestiongarage.mapper.VehiculeMapper;
import com.sid.microservicegestiongarage.repository.GarageRepository;
import com.sid.microservicegestiongarage.repository.VehiculeRepository;
import com.sid.microservicegestiongarage.service.VehiculeService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class VehiculeServiceImpl implements VehiculeService {

    private final VehiculeRepository vehiculeRepository;
    private final GarageRepository garageRepository;
    private final VehiculeMapper vehiculeMapper;
    private final VehiculeEventPublisher publisher;
    private static final int GARAGE_CAPACITY = 50;

    public VehiculeServiceImpl(VehiculeRepository vehiculeRepository, GarageRepository garageRepository, VehiculeMapper vehiculeMapper, VehiculeEventPublisher publisher) {
        this.vehiculeRepository = vehiculeRepository;
        this.garageRepository = garageRepository;
        this.vehiculeMapper = vehiculeMapper;
        this.publisher = publisher;
    }

    @Override
    public VehiculeDTO addToGarage(Long garageId, VehiculeDTO vehiculeDTO) {
        Garage garage = garageRepository.findById(garageId)
                .orElseThrow(() -> new NotFoundException("Garage " + garageId + " introuvable"));
        long count = vehiculeRepository.countByGarageId(garageId);
        if (count >= GARAGE_CAPACITY) {
            throw new CapacityExceededException("Quota de 50 véhicules atteint pour le garage " + garageId);
        }


        Vehicule vehicule = vehiculeMapper.toEntity(vehiculeDTO);
        vehicule.setGarage(garage);
        vehicule = vehiculeRepository.save(vehicule);


        publisher.publish(new VehiculeCreatedEventDTO(vehicule.getId(), vehicule.getBrand(), vehicule.getModel(), garage.getId()));
        return vehiculeMapper.toDto(vehicule);
    }


    @Override
    public VehiculeDTO updateVehicule(Long id, VehiculeDTO dto) {
        Vehicule v = vehiculeRepository.findById(id).orElseThrow(() -> new NotFoundException("Véhicule " + id + " introuvable"));
        vehiculeMapper.updateFromDto(dto, v);
        return vehiculeMapper.toDto(v);
    }

    @Override
    public void deleteVehicule(Long id) {
        vehiculeRepository.deleteById(id);
    }


    @Transactional(readOnly = true)
    public Page<VehiculeDTO> listByGarageId(Long garageId, Pageable pageable) {
        return vehiculeRepository.findByGarageId(garageId, pageable).map(vehiculeMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<VehiculeDTO> listByModel(String model, Pageable pageable) {
        return vehiculeRepository.findByModelIgnoreCase(model, pageable).map(vehiculeMapper::toDto);
    }


}
