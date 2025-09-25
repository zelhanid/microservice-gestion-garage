package com.sid.microservicegestiongarage.mapper;

import com.sid.microservicegestiongarage.dto.OpeningTimeDTO;
import com.sid.microservicegestiongarage.entity.OpeningTime;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface OpeningTimeMapper {
    OpeningTimeDTO toDto(OpeningTime openingTime);
    OpeningTime toEntity(OpeningTimeDTO openingTimeDTO);
}
