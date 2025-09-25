package com.sid.microservicegestiongarage.serviceImpl;

import com.sid.microservicegestiongarage.dto.AccessoireDTO;
import com.sid.microservicegestiongarage.entity.Accessoire;
import com.sid.microservicegestiongarage.entity.Vehicule;
import com.sid.microservicegestiongarage.exception.NotFoundException;
import com.sid.microservicegestiongarage.mapper.AccessoireMapper;
import com.sid.microservicegestiongarage.repository.AccessoireRepository;
import com.sid.microservicegestiongarage.repository.VehiculeRepository;
import com.sid.microservicegestiongarage.service.AccessoireService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class AccessoireServiceImpl implements AccessoireService {
    private final AccessoireRepository accessoryRepository;
    private final VehiculeRepository vehiculeRepository;
    private final AccessoireMapper accessoireMapper;

    public AccessoireServiceImpl(AccessoireRepository accessoryRepository, VehiculeRepository vehiculeRepository, AccessoireMapper accessoireMapper) {
        this.accessoryRepository = accessoryRepository;
        this.vehiculeRepository = vehiculeRepository;
        this.accessoireMapper = accessoireMapper;
    }

    @Override
    public AccessoireDTO createAccessoire(AccessoireDTO accessoireDTO) {
        Vehicule v = vehiculeRepository.findById(accessoireDTO.vehiculeId())
                .orElseThrow(() -> new NotFoundException("Véhicule " + accessoireDTO.vehiculeId() + " introuvable"));
        Accessoire accessoire = accessoireMapper.toEntity(accessoireDTO);
        accessoire.setVehicule(v);
        return accessoireMapper.toDto(accessoryRepository.save(accessoire));
    }

    @Override
    public AccessoireDTO updateAccessoire(Long id, AccessoireDTO accessoireDTO) {
        Accessoire accessoire = accessoryRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Accessoire " + id + " introuvable"));
        accessoireMapper.updateFromDto(accessoireDTO, accessoire);
        if (accessoireDTO.vehiculeId() != null) {
            Vehicule v = vehiculeRepository.findById(accessoireDTO.vehiculeId())
                    .orElseThrow(() -> new NotFoundException("Véhicule " + accessoireDTO.vehiculeId() + " introuvable"));
            accessoire.setVehicule(v);
        }
        return accessoireMapper.toDto(accessoire);
    }

    @Override
    public void deleteAccessoire(Long id) {
        accessoryRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AccessoireDTO> listByVehicule(Long vehiculeId) {
        List<AccessoireDTO> list = accessoryRepository.findByVehiculeId(vehiculeId).stream().map(accessoireMapper::toDto).toList();
        if (list.isEmpty()) {
            throw new NotFoundException("Pas d'accessoire trouvé pour le véhicule : " + vehiculeId);
        }
        return list;
    }

}
