package com.flashSale.inventory.mapper;

import com.flashSale.inventory.dto.InventoryResponseDto;
import com.flashSale.inventory.entity.Inventory;
import org.mapstruct.Mapper;

@Mapper(config = CentralMapperConfig.class)
public interface InventoryMapper {

    InventoryResponseDto toResponseDto(Inventory inventory);
}