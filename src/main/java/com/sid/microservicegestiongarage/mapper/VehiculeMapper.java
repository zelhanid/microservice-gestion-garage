package com.sid.microservicegestiongarage.mapper;

import com.sid.microservicegestiongarage.dto.VehiculeDTO;
import com.sid.microservicegestiongarage.entity.Vehicule;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface VehiculeMapper {

    @Mapping(target = "garage.id", source = "garageId")
    Vehicule toEntity(VehiculeDTO dto);

    @Mapping(target = "garageId", source = "garage.id")
    VehiculeDTO toDto(Vehicule entity);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "garage", ignore = true)
    void updateFromDto(VehiculeDTO dto, @MappingTarget Vehicule entity);
}
