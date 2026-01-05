/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.jvm.custom.memory.arena.refactoring;

/**
 *
 * @author Dominic
 */
public class VectorStore {
    private final MemoryArena arena;
    private final VectorHeaderManager headerManager;
    private final VectorMemoryOperations memoryOps;
    
    public VectorStore(MemoryArena arena) {
        this.arena = arena;
        this.headerManager = new VectorHeaderManager(arena);
        this.memoryOps = new VectorMemoryOperations(arena);
    }
    
    // === REFACTOR: Replace Data Value with Object ===
    public MemoryAddress createVector(int initialCapacity) {
        if (initialCapacity < 0) {
            throw new IllegalArgumentException("Initial capacity cannot be negative");
        }
        
        MemoryAddress vectorAddr = arena.alloc(VectorHeaderManager.HEADER_SIZE);
        headerManager.initialize(vectorAddr, initialCapacity);
        
        return vectorAddr;
    }
    
    public int getLength(MemoryAddress vectorAddr) {
        validateVector(vectorAddr);
        return headerManager.getLength(vectorAddr);
    }
    
    public int getCapacity(MemoryAddress vectorAddr) {
        validateVector(vectorAddr);
        return headerManager.getCapacity(vectorAddr);
    }
    
    public void append(MemoryAddress vectorAddr, int value) {
        validateVector(vectorAddr);
        
        int length = headerManager.getLength(vectorAddr);
        int capacity = headerManager.getCapacity(vectorAddr);
        
        if (length >= capacity) {
            grow(vectorAddr);
            capacity = headerManager.getCapacity(vectorAddr);
        }
        
        memoryOps.writeElement(vectorAddr, length, value);
        headerManager.setLength(vectorAddr, length + 1);
    }
    
    public int get(MemoryAddress vectorAddr, int index) {
        validateVector(vectorAddr);
        validateIndex(vectorAddr, index);
        return memoryOps.readElement(vectorAddr, index);
    }
    
    public void set(MemoryAddress vectorAddr, int index, int value) {
        validateVector(vectorAddr);
        validateIndex(vectorAddr, index);
        memoryOps.writeElement(vectorAddr, index, value);
    }
    
    private void grow(MemoryAddress vectorAddr) {
        int oldCapacity = headerManager.getCapacity(vectorAddr);
        int newCapacity = calculateNewCapacity(oldCapacity);
        
        MemoryAddress oldDataPtr = headerManager.getDataPointer(vectorAddr);
        int oldLength = headerManager.getLength(vectorAddr);
        
        MemoryAddress newDataPtr = arena.alloc(newCapacity * VectorHeaderManager.ELEMENT_SIZE);
        
        if (!oldDataPtr.isNull() && oldLength > 0) {
            memoryOps.copyData(oldDataPtr, newDataPtr, oldLength);
        }
        
        headerManager.setCapacity(vectorAddr, newCapacity);
        headerManager.setDataPointer(vectorAddr, newDataPtr);
    }
    
    private int calculateNewCapacity(int oldCapacity) {
        if (oldCapacity == 0) return 1;
        int newCapacity = (int)(oldCapacity * VectorHeaderManager.GROWTH_FACTOR);
        return newCapacity == oldCapacity ? oldCapacity + 1 : newCapacity;
    }
    
    // === REFACTOR: Extract Method ===
    private void validateVector(MemoryAddress vectorAddr) {
        if (!vectorAddr.isValid()) {
            throw new IllegalArgumentException("Invalid vector address");
        }
        headerManager.validate(vectorAddr);
    }
    
    private void validateIndex(MemoryAddress vectorAddr, int index) {
        int length = headerManager.getLength(vectorAddr);
        if (index < 0 || index >= length) {
            throw new IndexOutOfBoundsException(
                String.format("Index %d out of bounds for vector of length %d", index, length)
            );
        }
    }
    
    public void printVector(MemoryAddress vectorAddr) {
        validateVector(vectorAddr);
        int length = getLength(vectorAddr);
        System.out.print("[");
        for (int i = 0; i < length; i++) {
            System.out.print(get(vectorAddr, i));
            if (i < length - 1) System.out.print(", ");
        }
        System.out.println("] (capacity: " + getCapacity(vectorAddr) + ")");
    }
}

// === REFACTOR: Extract Class - VectorHeaderManager ===
class VectorHeaderManager {
    public static final int LENGTH_OFFSET = 0;
    public static final int CAPACITY_OFFSET = 4;
    public static final int DATA_PTR_OFFSET = 8;
    public static final int HEADER_SIZE = 12;
    public static final int ELEMENT_SIZE = 4;
    public static final double GROWTH_FACTOR = 1.5;
    
    private final MemoryArena arena;
    
    public VectorHeaderManager(MemoryArena arena) {
        this.arena = arena;
    }
    
    public void initialize(MemoryAddress vectorAddr, int initialCapacity) {
        arena.putInt(vectorAddr.add(LENGTH_OFFSET), 0);
        arena.putInt(vectorAddr.add(CAPACITY_OFFSET), initialCapacity);
        
        MemoryAddress dataAddr = initialCapacity > 0 
            ? arena.alloc(initialCapacity * ELEMENT_SIZE)
            : MemoryAddress.NULL;
        arena.putInt(vectorAddr.add(DATA_PTR_OFFSET), dataAddr.getAddress());
    }
    
    public int getLength(MemoryAddress vectorAddr) {
        return arena.getInt(vectorAddr.add(LENGTH_OFFSET));
    }
    
    public void setLength(MemoryAddress vectorAddr, int length) {
        arena.putInt(vectorAddr.add(LENGTH_OFFSET), length);
    }
    
    public int getCapacity(MemoryAddress vectorAddr) {
        return arena.getInt(vectorAddr.add(CAPACITY_OFFSET));
    }
    
    public void setCapacity(MemoryAddress vectorAddr, int capacity) {
        arena.putInt(vectorAddr.add(CAPACITY_OFFSET), capacity);
    }
    
    public MemoryAddress getDataPointer(MemoryAddress vectorAddr) {
        int ptr = arena.getInt(vectorAddr.add(DATA_PTR_OFFSET));
        return new MemoryAddress(ptr);
    }
    
    public void setDataPointer(MemoryAddress vectorAddr, MemoryAddress dataPtr) {
        arena.putInt(vectorAddr.add(DATA_PTR_OFFSET), dataPtr.getAddress());
    }
    
    public void validate(MemoryAddress vectorAddr) {
        if (vectorAddr.getAddress() + HEADER_SIZE > arena.used()) {
            throw new InvalidAddressException(
                new PointerValidationContext(
                    vectorAddr, HEADER_SIZE, arena.used(), arena.capacity()
                )
            );
        }
    }
}

// === REFACTOR: Extract Class - VectorMemoryOperations ===
class VectorMemoryOperations {
    private final MemoryArena arena;
    
    public VectorMemoryOperations(MemoryArena arena) {
        this.arena = arena;
    }
    
    public void writeElement(MemoryAddress vectorAddr, int index, int value) {
        MemoryAddress dataPtr = getDataPointer(vectorAddr);
        if (dataPtr.isNull()) {
            throw new RuntimeException("Vector data pointer is null");
        }
        MemoryAddress elementAddr = calculateElementAddress(dataPtr, index);
        arena.putInt(elementAddr, value);
    }
    
    public int readElement(MemoryAddress vectorAddr, int index) {
        MemoryAddress dataPtr = getDataPointer(vectorAddr);
        if (dataPtr.isNull()) {
            throw new RuntimeException("Vector data pointer is null");
        }
        MemoryAddress elementAddr = calculateElementAddress(dataPtr, index);
        return arena.getInt(elementAddr);
    }
    
    public void copyData(MemoryAddress source, MemoryAddress dest, int length) {
        for (int i = 0; i < length; i++) {
            int value = arena.getInt(calculateElementAddress(source, i));
            arena.putInt(calculateElementAddress(dest, i), value);
        }
    }
    
    private MemoryAddress getDataPointer(MemoryAddress vectorAddr) {
        int ptr = arena.getInt(vectorAddr.add(VectorHeaderManager.DATA_PTR_OFFSET));
        return new MemoryAddress(ptr);
    }
    
    private MemoryAddress calculateElementAddress(MemoryAddress dataPtr, int index) {
        return dataPtr.add(index * VectorHeaderManager.ELEMENT_SIZE);
    }
}
