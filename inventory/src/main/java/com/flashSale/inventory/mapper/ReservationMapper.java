package com.flashsale.inventory.mapper;


import com.flashsale.inventory.dto.ReservationResponseDto;
import com.flashsale.inventory.entity.Reservation;
import org.mapstruct.Mapper;

@Mapper(config = CentralMapperConfig.class)
public interface ReservationMapper {

    ReservationResponseDto toResponseDto(Reservation reservation);
}
