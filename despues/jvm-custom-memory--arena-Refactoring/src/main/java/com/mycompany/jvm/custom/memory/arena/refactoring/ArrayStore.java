/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.jvm.custom.memory.arena.refactoring;

/**
 *
 * @author Dominic
 */
public class ArrayStore {
    private final MemoryArena arena;
    private final MemoryLayoutCalculator layoutCalculator;
    private static final int LENGTH_OFFSET = 0;
    private static final int DATA_OFFSET = 4;

    public ArrayStore(MemoryArena arena) {
        this.arena = arena;
        this.layoutCalculator = new MemoryLayoutCalculator(arena);
    }

    public MemoryAddress createArray(int length, int elementSize) {
        if (length < 0) {
            throw new IllegalArgumentException("Array length cannot be negative");
        }
        if (elementSize <= 0) {
            throw new IllegalArgumentException("Element size must be positive");
        }
        
        int totalSize = DATA_OFFSET + (length * elementSize);
        MemoryAddress arrayAddr = arena.alloc(totalSize);
        
        arena.putInt(arrayAddr.add(LENGTH_OFFSET), length);
        
        return arrayAddr;
    }

    public int getLength(MemoryAddress arrayAddr) {
        validateArray(arrayAddr);
        return arena.getInt(arrayAddr.add(LENGTH_OFFSET));
    }

    // === REFACTOR: Move Method - getElementSize movido a MemoryLayoutCalculator ===
    public int getElementSize(MemoryAddress arrayAddr) {
        validateArray(arrayAddr);
        return layoutCalculator.calculateElementSize(arrayAddr, DATA_OFFSET);
    }

    public int getInt(MemoryAddress arrayAddr, int index) {
        validateArrayAndIndex(arrayAddr, index);
        MemoryAddress elementAddr = calculateElementAddress(arrayAddr, index, 4);
        return arena.getInt(elementAddr);
    }

    public void setInt(MemoryAddress arrayAddr, int index, int value) {
        validateArrayAndIndex(arrayAddr, index);
        MemoryAddress elementAddr = calculateElementAddress(arrayAddr, index, 4);
        arena.putInt(elementAddr, value);
    }

    // === REFACTOR: Extract Method - Validación común ===
    private void validateArrayAndIndex(MemoryAddress arrayAddr, int index) {
        validateArray(arrayAddr);
        int length = getLength(arrayAddr);
        validateIndex(index, length);
    }

    private void validateArray(MemoryAddress ptr) {
        if (!ptr.isValid()) {
            throw new InvalidAddressException(
                new PointerValidationContext(ptr, DATA_OFFSET, arena.used(), arena.capacity())
            );
        }
    }

    private void validateIndex(int index, int length) {
        if (index < 0 || index >= length) {
            throw new IndexOutOfBoundsException(
                String.format("Index %d out of bounds for array of length %d", index, length)
            );
        }
    }

    private MemoryAddress calculateElementAddress(MemoryAddress arrayAddr, int index, int elementSize) {
        return arrayAddr.add(DATA_OFFSET + (index * elementSize));
    }

    public void printArray(MemoryAddress arrayAddr) {
        validateArray(arrayAddr);
        int length = getLength(arrayAddr);
        System.out.print("[");
        for (int i = 0; i < length; i++) {
            System.out.print(getInt(arrayAddr, i));
            if (i < length - 1) {
                System.out.print(", ");
            }
        }
        System.out.println("]");
    }
}