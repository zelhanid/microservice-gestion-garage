package com.sid.microservicegestiongarage.mapper;


import com.sid.microservicegestiongarage.dto.AccessoireDTO;
import com.sid.microservicegestiongarage.entity.Accessoire;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface AccessoireMapper {

    @Mapping(target = "vehicule.id", source = "vehiculeId")
    Accessoire toEntity(AccessoireDTO dto);

    @Mapping(target = "vehiculeId", source = "vehicule.id")
    @Mapping(target = "accessoireType", source = "accessoireType")
    AccessoireDTO toDto(Accessoire entity);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "accessoireType", source = "accessoireType")
    @Mapping(target = "vehicule", ignore = true)
    void updateFromDto(AccessoireDTO dto, @MappingTarget Accessoire entity);
}
