/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.jvm.custom.memory.arena.refactoring;

/**
 *
 * @author Dominic
 */

public class OutOfMemoryException extends MemoryException {
    private final MemoryAllocationContext context;

    // === REFACTOR: Long Parameter List reemplazado por Parameter Object ===
    public OutOfMemoryException(MemoryAllocationContext context) {
        super(String.format(
            "Out of memory! %s",
            context.toErrorMessage()
        ));
        this.context = context;
    }

    public MemoryAllocationContext getContext() {
        return context;
    }

    // Getters delegados al contexto
    public int getRequestedSize() {
        return context.getRequestedSize();
    }

    public int getAvailable() {
        return context.getAvailable();
    }

    public int getCapacity() {
        return context.getCapacity();
    }

    public int getCurrentOffset() {
        return context.getCurrentOffset();
    }
}
