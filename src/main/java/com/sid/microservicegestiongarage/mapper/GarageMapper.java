package com.sid.microservicegestiongarage.mapper;

import com.sid.microservicegestiongarage.dto.GarageDTO;
import com.sid.microservicegestiongarage.entity.Garage;
import org.mapstruct.*;


@Mapper(componentModel = "spring")
public interface GarageMapper {
    Garage toEntity(GarageDTO dto);

    GarageDTO toDto(Garage entity);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateFromDto(GarageDTO dto, @MappingTarget Garage entity);
}
