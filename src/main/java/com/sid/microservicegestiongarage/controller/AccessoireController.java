package com.sid.microservicegestiongarage.controller;

import com.sid.microservicegestiongarage.dto.AccessoireDTO;
import com.sid.microservicegestiongarage.service.AccessoireService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/accessoires")
public class AccessoireController {

    private final AccessoireService accessoireService;

    public AccessoireController(AccessoireService accessoireService) {
        this.accessoireService = accessoireService;
    }

    @PostMapping
    public AccessoireDTO createAccessoire(@RequestBody AccessoireDTO accessoireDTO) {
        return accessoireService.createAccessoire(accessoireDTO);
    }

    @PutMapping("/{id}")
    public AccessoireDTO updateAccessoire(@PathVariable Long id, @RequestBody AccessoireDTO accessoireDTO) {
        return accessoireService.updateAccessoire(id, accessoireDTO);
    }

    @DeleteMapping("/{id}")
    public void deleteAccessoire(@PathVariable Long id) {
        accessoireService.deleteAccessoire(id);
    }

    @GetMapping("/by-vehicule/{vehiculeId}")
    public List<AccessoireDTO> getAllAccessoiresByVehicule(@PathVariable Long vehiculeId) {
        return accessoireService.listByVehicule(vehiculeId);
    }
}
