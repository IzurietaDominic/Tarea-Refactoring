/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.jvm.custom.memory.arena.refactoring;

/**
 *
 * @author Dominic
 */

public class StringStore {
    private final MemoryArena arena;
    private static final int LENGTH_OFFSET = 0;
    private static final int DATA_OFFSET = 4;
    private static final int CHAR_SIZE = 2;

    public StringStore(MemoryArena arena) {
        this.arena = arena;
    }

    public MemoryAddress createString(String s) {
        if (s == null) {
            throw new IllegalArgumentException("String cannot be null");
        }
        
        int length = s.length();
        int totalSize = DATA_OFFSET + (length * CHAR_SIZE);
        MemoryAddress stringAddr = arena.alloc(totalSize);
        
        arena.putInt(stringAddr.add(LENGTH_OFFSET), length);
        
        for (int i = 0; i < length; i++) {
            char c = s.charAt(i);
            MemoryAddress charAddr = calculateCharAddress(stringAddr, i);
            arena.putChar(charAddr, c);
        }
        
        return stringAddr;
    }

    public String getString(MemoryAddress stringAddr) {
        validateString(stringAddr);
        int length = getStringLength(stringAddr);
        
        if (length == 0) {
            return "";
        }
        
        char[] chars = new char[length];
        for (int i = 0; i < length; i++) {
            MemoryAddress charAddr = calculateCharAddress(stringAddr, i);
            chars[i] = arena.getChar(charAddr);
        }
        
        return new String(chars);
    }

    public int getStringLength(MemoryAddress stringAddr) {
        validateString(stringAddr);
        return arena.getInt(stringAddr.add(LENGTH_OFFSET));
    }

    // === REFACTOR: Extract Method para eliminar Duplicate Code ===
    public char getCharAt(MemoryAddress stringAddr, int index) {
        validateStringAndIndex(stringAddr, index);
        MemoryAddress charAddr = calculateCharAddress(stringAddr, index);
        return arena.getChar(charAddr);
    }

    public void setCharAt(MemoryAddress stringAddr, int index, char c) {
        validateStringAndIndex(stringAddr, index);
        MemoryAddress charAddr = calculateCharAddress(stringAddr, index);
        arena.putChar(charAddr, c);
    }
    
    // === REFACTOR: Método extraído para validación común ===
    private void validateStringAndIndex(MemoryAddress stringAddr, int index) {
        validateString(stringAddr);
        int length = getStringLength(stringAddr);
        if (index < 0 || index >= length) {
            throw new IndexOutOfBoundsException(
                String.format("Index %d out of bounds for string of length %d", index, length)
            );
        }
    }
    
    private MemoryAddress calculateCharAddress(MemoryAddress stringAddr, int index) {
        return stringAddr.add(DATA_OFFSET + (index * CHAR_SIZE));
    }

    private void validateString(MemoryAddress ptr) {
        if (!ptr.isValid()) {
            throw new InvalidAddressException(
                new PointerValidationContext(ptr, DATA_OFFSET, arena.used(), arena.capacity())
            );
        }
    }

    public void printString(MemoryAddress stringAddr) {
        validateString(stringAddr);
        String s = getString(stringAddr);
        System.out.println("\"" + s + "\" (length: " + getStringLength(stringAddr) + ")");
    }
}
