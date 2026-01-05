/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.jvm.custom.memory.arena.refactoring;

/**
 *
 * @author Dominic
 */
public class InvalidAddressException extends MemoryException {
    private final PointerValidationContext context;

    // === REFACTOR: Long Parameter List reemplazado por Parameter Object ===
    public InvalidAddressException(PointerValidationContext context) {
        super(String.format(
            "Invalid memory access! Address %s with %d bytes needed, but allocated boundary is %d (capacity: %d)",
            context.getPointer(), context.getSizeNeeded(), context.getAllocatedBoundary(), context.getCapacity()
        ));
        this.context = context;
    }

    public PointerValidationContext getContext() {
        return context;
    }

    // Getters delegados
    public MemoryAddress getAddress() {
        return context.getPointer();
    }

    public int getBytesNeeded() {
        return context.getSizeNeeded();
    }

    public int getAllocatedBoundary() {
        return context.getAllocatedBoundary();
    }

    public int getCapacity() {
        return context.getCapacity();
    }
}