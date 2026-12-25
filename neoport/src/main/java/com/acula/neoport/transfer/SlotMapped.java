package com.acula.neoport.transfer;

/**
 * Implemented by item handlers whose slots belong to other handlers. Different views of one inventory, such as
 * the sides of a machine, then share the changes that are still pending in a transaction.
 */
public interface SlotMapped {
    Object slotOwner(int slot);

    int ownerSlot(int slot);
}
