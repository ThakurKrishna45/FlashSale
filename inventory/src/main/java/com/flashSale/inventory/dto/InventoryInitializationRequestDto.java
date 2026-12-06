package com.flashSale.inventory.dto;

import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;

@Getter
@Setter
public class InventoryInitializationRequestDto {
    @NotNull
    @Positive
    private Integer totalQuantity;
}