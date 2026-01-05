/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.jvm.custom.memory.arena.refactoring;

/**
 *
 * @author Dominic
 */
public class InvalidPointerException extends MemoryException {
    private final PointerValidationContext context;

    // === REFACTOR: Long Parameter List reemplazado por Parameter Object ===
    public InvalidPointerException(PointerValidationContext context) {
        super(String.format(
            "Invalid pointer! Pointer %s (size needed: %d) exceeds allocated boundary %d (capacity: %d). Use NULL for null pointer.",
            context.getPointer(), context.getSizeNeeded(), context.getAllocatedBoundary(), context.getCapacity()
        ));
        this.context = context;
    }

    public PointerValidationContext getContext() {
        return context;
    }

    public MemoryAddress getPointer() {
        return context.getPointer();
    }

    public int getSizeNeeded() {
        return context.getSizeNeeded();
    }

    public int getAllocatedBoundary() {
        return context.getAllocatedBoundary();
    }

    public int getCapacity() {
        return context.getCapacity();
    }
}
