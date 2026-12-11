package com.flashsale.inventory.mapper;

import com.flashsale.inventory.dto.InventoryResponseDto;
import com.flashsale.inventory.entity.Inventory;
import org.mapstruct.Mapper;

@Mapper(config = CentralMapperConfig.class)
public interface InventoryMapper {

    InventoryResponseDto toResponseDto(Inventory inventory);
}