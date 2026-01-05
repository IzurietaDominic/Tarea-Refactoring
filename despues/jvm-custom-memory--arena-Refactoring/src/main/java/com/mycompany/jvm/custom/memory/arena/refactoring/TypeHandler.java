/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.jvm.custom.memory.arena.refactoring;

/**
 *
 * @author Dominic
 */
public interface TypeHandler<T> {

    void write(MemoryArena arena, MemoryAddress address, T value);

    T read(MemoryArena arena, MemoryAddress address);

    int size();

    // Implementaciones específicas por tipo
    class IntHandler implements TypeHandler<Integer> {

        public void write(MemoryArena arena, MemoryAddress address, Integer value) {
            arena.writeBigEndian(address, value & 0xFFFFFFFFL, 4);
        }

        public Integer read(MemoryArena arena, MemoryAddress address) {
            return (int) arena.readBigEndian(address, 4);
        }

        public int size() {
            return 4;
        }
    }

    class LongHandler implements TypeHandler<Long> {

        public void write(MemoryArena arena, MemoryAddress address, Long value) {
            arena.writeBigEndian(address, value, 8);
        }

        public Long read(MemoryArena arena, MemoryAddress address) {
            return arena.readBigEndian(address, 8);
        }

        public int size() {
            return 8;
        }
    }

    class ShortHandler implements TypeHandler<Short> {

        public void write(MemoryArena arena, MemoryAddress address, Short value) {
            arena.writeBigEndian(address, value & 0xFFFFL, 2);
        }

        public Short read(MemoryArena arena, MemoryAddress address) {
            return (short) arena.readBigEndian(address, 2);
        }

        public int size() {
            return 2;
        }
    }

    class CharHandler implements TypeHandler<Character> {

        public void write(MemoryArena arena, MemoryAddress address, Character value) {
            arena.writeBigEndian(address, value & 0xFFFFL, 2);
        }

        public Character read(MemoryArena arena, MemoryAddress address) {
            return (char) arena.readBigEndian(address, 2);
        }

        public int size() {
            return 2;
        }
    }

    class BooleanHandler implements TypeHandler<Boolean> {

        public void write(MemoryArena arena, MemoryAddress address, Boolean value) {
            arena.getMemory()[address.getAddress()] = (byte) (value ? 1 : 0);
        }

        public Boolean read(MemoryArena arena, MemoryAddress address) {
            return arena.getMemory()[address.getAddress()] != 0;
        }

        public int size() {
            return 1;
        }
    }

    class ByteHandler implements TypeHandler<Byte> {

        public void write(MemoryArena arena, MemoryAddress address, Byte value) {
            arena.getMemory()[address.getAddress()] = value;
        }

        public Byte read(MemoryArena arena, MemoryAddress address) {
            return arena.getMemory()[address.getAddress()];
        }

        public int size() {
            return 1;
        }
    }
}
