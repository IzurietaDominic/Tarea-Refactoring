/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.jvm.custom.memory.arena.refactoring;

/**
 *
 * @author Dominic
 */
public class MemoryAddress {
    private final int address;
    
    public static final MemoryAddress NULL = new MemoryAddress(-1);
    public static final int INT_SIZE = 4;
    public static final int SHORT_SIZE = 2;
    public static final int CHAR_SIZE = 2;
    public static final int LONG_SIZE = 8;
    public static final int BOOLEAN_SIZE = 1;
    
    public MemoryAddress(int address) {
        this.address = address;
    }
    
    public MemoryAddress add(int offset) {
        return new MemoryAddress(this.address + offset);
    }
    
    public MemoryAddress add(MemoryAddress offset) {
        return new MemoryAddress(this.address + offset.address);
    }
    
    public MemoryAddress align(int alignment) {
        if (alignment <= 0) return this;
        int remainder = address % alignment;
        return remainder == 0 ? this : new MemoryAddress(address + (alignment - remainder));
    }
    
    public int getAddress() {
        return address;
    }
    
    public boolean isNull() {
        return address == -1;
    }
    
    public boolean isValid() {
        return address >= 0;
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof MemoryAddress)) return false;
        return this.address == ((MemoryAddress) obj).address;
    }
    
    @Override
    public int hashCode() {
        return Integer.hashCode(address);
    }
    
    @Override
    public String toString() {
        return isNull() ? "NULL" : "0x" + Integer.toHexString(address).toUpperCase();
    }
}
