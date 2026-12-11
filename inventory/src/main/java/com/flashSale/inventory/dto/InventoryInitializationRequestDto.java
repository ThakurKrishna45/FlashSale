package com.flashsale.inventory.dto;

import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;
import jakarta.validation.constraints.NotNull;

@Getter
@Setter
public class InventoryInitializationRequestDto {
    @NotNull
    @Positive
    private Integer totalQuantity;
}