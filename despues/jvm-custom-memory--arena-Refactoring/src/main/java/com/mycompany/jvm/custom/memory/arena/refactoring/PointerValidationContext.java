/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.jvm.custom.memory.arena.refactoring;

/**
 *
 * @author Dominic
 */
public class PointerValidationContext {
    private final MemoryAddress pointer;
    private final int sizeNeeded;
    private final int allocatedBoundary;
    private final int capacity;
    
    public PointerValidationContext(MemoryAddress pointer, int sizeNeeded, int allocatedBoundary, int capacity) {
        this.pointer = pointer;
        this.sizeNeeded = sizeNeeded;
        this.allocatedBoundary = allocatedBoundary;
        this.capacity = capacity;
        
        validate();
    }
    
    private void validate() {
        if (sizeNeeded < 0) throw new IllegalArgumentException("Size needed cannot be negative");
        if (allocatedBoundary < 0) throw new IllegalArgumentException("Allocated boundary cannot be negative");
        if (capacity < 0) throw new IllegalArgumentException("Capacity cannot be negative");
    }
    
    public MemoryAddress getPointer() { return pointer; }
    public int getSizeNeeded() { return sizeNeeded; }
    public int getAllocatedBoundary() { return allocatedBoundary; }
    public int getCapacity() { return capacity; }
    
    public boolean isValid() {
        return pointer.isValid() && 
               pointer.getAddress() + sizeNeeded <= allocatedBoundary;
    }
}
