package com.flashSale.inventory.mapper;


import com.flashSale.inventory.dto.ReservationResponseDto;
import com.flashSale.inventory.entity.Reservation;
import org.mapstruct.Mapper;

@Mapper(config = CentralMapperConfig.class)
public interface ReservationMapper {

    ReservationResponseDto toResponseDto(Reservation reservation);
}
