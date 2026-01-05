/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.jvm.custom.memory.arena.refactoring;

/**
 *
 * @author Dominic
 */
public class MemoryAllocationContext {
    private final int requestedSize;
    private final int available;
    private final int capacity;
    private final int currentOffset;
    
    public MemoryAllocationContext(int requestedSize, int available, int capacity, int currentOffset) {
        this.requestedSize = requestedSize;
        this.available = available;
        this.capacity = capacity;
        this.currentOffset = currentOffset;
        
        validate();
    }
    
    private void validate() {
        if (requestedSize < 0) throw new IllegalArgumentException("Requested size cannot be negative");
        if (available < 0) throw new IllegalArgumentException("Available memory cannot be negative");
        if (capacity < 0) throw new IllegalArgumentException("Capacity cannot be negative");
        if (currentOffset < 0) throw new IllegalArgumentException("Current offset cannot be negative");
    }
    
    public int getRequestedSize() { return requestedSize; }
    public int getAvailable() { return available; }
    public int getCapacity() { return capacity; }
    public int getCurrentOffset() { return currentOffset; }
    
    public String toErrorMessage() {
        return String.format(
            "Requested: %d bytes, Available: %d bytes, Capacity: %d bytes, Used: %d bytes",
            requestedSize, available, capacity, currentOffset
        );
    }
}
