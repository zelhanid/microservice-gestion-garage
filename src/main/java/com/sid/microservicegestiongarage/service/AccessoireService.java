package com.sid.microservicegestiongarage.service;

import com.sid.microservicegestiongarage.dto.AccessoireDTO;
import java.util.List;


public interface AccessoireService {
    AccessoireDTO createAccessoire(AccessoireDTO dto);
    AccessoireDTO updateAccessoire(Long id, AccessoireDTO dto);
    void deleteAccessoire(Long id);
    List<AccessoireDTO> listByVehicule(Long vehiculeId);
}
