package com.sid.microservicegestiongarage.controller;

import com.sid.microservicegestiongarage.dto.VehiculeDTO;
import com.sid.microservicegestiongarage.service.VehiculeService;
import org.springframework.data.domain.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/vehicules")
public class VehiculeController {
    private final VehiculeService vehiculeService;

    public VehiculeController(VehiculeService vehiculeService) {
        this.vehiculeService = vehiculeService;
    }

    @PostMapping("/garages/{garageId}")
    public VehiculeDTO addToGarage(@PathVariable Long garageId, @RequestBody VehiculeDTO dto) {
        return vehiculeService.addToGarage(garageId, dto);
    }

    @PutMapping("/{id}")
    public VehiculeDTO updateVehicule(@PathVariable Long id, @RequestBody VehiculeDTO vehiculeDTO) {
        return vehiculeService.updateVehicule(id, vehiculeDTO);
    }

    @DeleteMapping("/{id}")
    public void deleteVehicule(@PathVariable Long id) {
        vehiculeService.deleteVehicule(id);
    }

    @GetMapping("/garages/{garageId}")
    public Page<VehiculeDTO> listByGarageId(@PathVariable Long garageId,
                                            @RequestParam(defaultValue = "0") int page,
                                            @RequestParam(defaultValue = "10") int size) {
        return vehiculeService.listByGarageId(garageId, PageRequest.of(page, size));
    }

    @GetMapping("/model/{model}")
    public Page<VehiculeDTO> listByModel(@PathVariable String model,
                                         @RequestParam(defaultValue = "0") int page,
                                         @RequestParam(defaultValue = "10") int size) {
        return vehiculeService.listByModel(model, PageRequest.of(page, size));
    }
}
