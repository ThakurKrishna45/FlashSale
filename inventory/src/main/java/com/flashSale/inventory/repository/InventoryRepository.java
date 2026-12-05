package com.flashSale.inventory.repository;


import com.flashSale.inventory.entity.Inventory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;


public interface InventoryRepository extends JpaRepository<Inventory, UUID> {

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
                UPDATE Inventory i
                SET i.availableQuantity = i.availableQuantity - :quantity,
                    i.reservedQuantity = i.reservedQuantity + :quantity,
                    i.version = i.version + 1
                WHERE i.ticketTypeId = :ticketTypeId
                  AND :quantity > 0
                  AND i.availableQuantity >= :quantity
            """)
    int reserveTickets(
            @Param("ticketTypeId") UUID ticketTypeId,
            @Param("quantity") Integer quantity
    );

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
                UPDATE Inventory i
                SET i.availableQuantity = i.availableQuantity + :quantity,
                    i.reservedQuantity = i.reservedQuantity - :quantity,
                    i.version = i.version + 1
                WHERE i.ticketTypeId = :ticketTypeId
                  AND i.reservedQuantity >= :quantity
            """)
    int releaseTickets(
            @Param("ticketTypeId") UUID ticketTypeId,
            @Param("quantity") Integer quantity
    );

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
                UPDATE Inventory i
                SET i.reservedQuantity = i.reservedQuantity - :quantity,
                    i.soldQuantity = i.soldQuantity + :quantity,
                    i.version = i.version + 1
                WHERE i.ticketTypeId = :ticketTypeId
                  AND i.reservedQuantity >= :quantity
            """)
    int confirmTickets(
            @Param("ticketTypeId") UUID ticketTypeId,
            @Param("quantity") Integer quantity
    );
}
