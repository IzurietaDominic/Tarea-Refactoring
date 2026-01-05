/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.jvm.custom.memory.arena.refactoring;

/**
 *
 * @author Dominic
 */
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MemoryArena {
    private final byte[] memory;
    private int offset = 0;
    private int alignmentWaste = 0;
    private List<MemoryRegion> regions = new ArrayList<>();
    private final Map<Class<?>, TypeHandler<?>> typeHandlers = new HashMap<>();
    
    public MemoryArena(int size) {
        memory = new byte[size];
        registerTypeHandlers();
    }
    
    private void registerTypeHandlers() {
        typeHandlers.put(Integer.class, new TypeHandler.IntHandler());
        typeHandlers.put(Long.class, new TypeHandler.LongHandler());
        typeHandlers.put(Short.class, new TypeHandler.ShortHandler());
        typeHandlers.put(Character.class, new TypeHandler.CharHandler());
        typeHandlers.put(Boolean.class, new TypeHandler.BooleanHandler());
        typeHandlers.put(Byte.class, new TypeHandler.ByteHandler());
    }
    
    // === REFACTOR: Replace Conditional with Polymorphism ===
    public <T> void write(MemoryAddress address, T value) {
        @SuppressWarnings("unchecked")
        TypeHandler<T> handler = (TypeHandler<T>) typeHandlers.get(value.getClass());
        if (handler == null) {
            throw new IllegalArgumentException("Unsupported type: " + value.getClass());
        }
        checkAddress(address, handler.size());
        handler.write(this, address, value);
    }
    
    public <T> T read(MemoryAddress address, Class<T> type) {
        @SuppressWarnings("unchecked")
        TypeHandler<T> handler = (TypeHandler<T>) typeHandlers.get(type);
        if (handler == null) {
            throw new IllegalArgumentException("Unsupported type: " + type);
        }
        checkAddress(address, handler.size());
        return handler.read(this, address);
    }
    
    // Métodos legacy mantenidos para compatibilidad
    public void putInt(MemoryAddress address, int value) {
        write(address, value);
    }
    
    public int getInt(MemoryAddress address) {
        return read(address, Integer.class);
    }
    
    public void putLong(MemoryAddress address, long value) {
        write(address, value);
    }
    
    public long getLong(MemoryAddress address) {
        return read(address, Long.class);
    }
    
    public void putShort(MemoryAddress address, short value) {
        write(address, value);
    }
    
    public short getShort(MemoryAddress address) {
        return read(address, Short.class);
    }
    
    public void putChar(MemoryAddress address, char value) {
        write(address, value);
    }
    
    public char getChar(MemoryAddress address) {
        return read(address, Character.class);
    }
    
    public void putBoolean(MemoryAddress address, boolean value) {
        write(address, value);
    }
    
    public boolean getBoolean(MemoryAddress address) {
        return read(address, Boolean.class);
    }
    
    public void putByte(MemoryAddress address, byte value) {
        write(address, value);
    }
    
    public byte getByte(MemoryAddress address) {
        return read(address, Byte.class);
    }
    
    // === Métodos genéricos para serialización big-endian ===
    void writeBigEndian(MemoryAddress address, long value, int size) {
        for (int i = 0; i < size; i++) {
            int shift = (size - 1 - i) * 8;
            memory[address.getAddress() + i] = (byte) ((value >>> shift) & 0xFF);
        }
    }
    
    long readBigEndian(MemoryAddress address, int size) {
        long result = 0;
        for (int i = 0; i < size; i++) {
            result = (result << 8) | (memory[address.getAddress() + i] & 0xFF);
        }
        return result;
    }
    
    // === Métodos de gestión de memoria ===
    public MemoryAddress alloc(int size) {
        if (offset + size > memory.length) {
            throw new OutOfMemoryException(
                new MemoryAllocationContext(size, remaining(), capacity(), offset)
            );
        }
        int start = offset;
        offset += size;
        return new MemoryAddress(start);
    }
    
    public MemoryAddress allocAligned(int size, int alignment) {
        MemoryAddress alignedAddress = new MemoryAddress(offset).align(alignment);
        int waste = alignedAddress.getAddress() - offset;
        
        if (alignedAddress.getAddress() + size > memory.length) {
            throw new OutOfMemoryException(
                new MemoryAllocationContext(size, remaining(), capacity(), offset)
            );
        }
        
        alignmentWaste += waste;
        offset = alignedAddress.getAddress() + size;
        return alignedAddress;
    }
    
    public void checkAddress(MemoryAddress address, int bytesNeeded) {
        if (!address.isValid() || address.getAddress() + bytesNeeded > offset) {
            throw new InvalidAddressException(
                new PointerValidationContext(address, bytesNeeded, offset, capacity())
            );
        }
    }
    
    // Getters y métodos utilitarios
    public byte[] getMemory() { return memory; }
    public int capacity() { return memory.length; }
    public int used() { return offset; }
    public int remaining() { return memory.length - offset; }
    public int getAlignmentWaste() { return alignmentWaste; }
    
    public void reset() {
        offset = 0;
        alignmentWaste = 0;
        regions.clear();
    }
    
    // Métodos de regiones (sin cambios significativos)
    public MemoryRegion createRegion(MemoryAddress startAddr, int size, String name) {
        // Implementación existente adaptada
        return null; // Simplificado para el ejemplo
    }
}
