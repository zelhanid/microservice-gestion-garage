package com.sid.microservicegestiongarage.serviceImpl;

import com.sid.microservicegestiongarage.dto.GarageDTO;
import com.sid.microservicegestiongarage.entity.Garage;
import com.sid.microservicegestiongarage.enums.VehiculeType;
import com.sid.microservicegestiongarage.exception.NotFoundException;
import com.sid.microservicegestiongarage.mapper.GarageMapper;
import com.sid.microservicegestiongarage.repository.AccessoireRepository;
import com.sid.microservicegestiongarage.repository.GarageRepository;
import com.sid.microservicegestiongarage.service.GarageService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

@Service
@Transactional
public class GarageServiceImpl implements GarageService {

    private final GarageRepository garageRepository;
    private final AccessoireRepository accessoryRepository;
    private final GarageMapper garageMapper;

    public GarageServiceImpl(GarageRepository garageRepository, AccessoireRepository accessoryRepository, GarageMapper garageMapper) {
        this.garageRepository = garageRepository;
        this.accessoryRepository = accessoryRepository;
        this.garageMapper = garageMapper;
    }

    @Override
    public GarageDTO createGarage(GarageDTO dto) {
        Garage garage = garageMapper.toEntity(dto);
        return garageMapper.toDto(garageRepository.save(garage));
    }

    @Override
    public GarageDTO updateGarage(Long id, GarageDTO garageDTO) {
        Garage garage = garageRepository.findById(id).orElseThrow(() -> new NotFoundException("Garage " + id + " introuvable"));
        garageMapper.updateFromDto(garageDTO, garage);
        return garageMapper.toDto(garageRepository.save(garage));
    }

    @Override
    public void deleteGarage(Long id) {
        garageRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public GarageDTO getGarageById(Long id) {
        return garageRepository.findById(id)
                .map(garageMapper::toDto)
                .orElseThrow(() -> new NotFoundException("Garage " + id + " introuvable"));
    }

    @Transactional(readOnly = true)
    public Page<GarageDTO> getAllGarages(Pageable pageable) {
        Page<Garage> page = garageRepository.findAll(pageable);
        return page.map(garageMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public List<GarageDTO> searchByAccessoryAvailability(String accessoryName) {
        List<GarageDTO> list = accessoryRepository.findGaragesHavingAccessory(accessoryName)
                .stream().map(garageMapper::toDto).toList();

        if (list.isEmpty()) {
            throw new NotFoundException("L'accessoire recherché est indisponible");
        }
        return list;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<GarageDTO> searchBySupportedType(VehiculeType type, Pageable pageable) {
        Page<GarageDTO> page = garageRepository
                .searchBySupportedType(type, pageable)
                .map(garageMapper::toDto);

        if (page.isEmpty()) {
            throw new NotFoundException("Aucun garage ne prend en charge le type: " + type);
        }
        return page;
    }
}
