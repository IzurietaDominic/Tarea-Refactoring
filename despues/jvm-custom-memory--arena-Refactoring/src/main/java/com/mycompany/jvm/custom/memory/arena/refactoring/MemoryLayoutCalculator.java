/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.jvm.custom.memory.arena.refactoring;

/**
 *
 * @author Dominic
 */
/**
 * Clase que encapsula cálculos relacionados con el layout de memoria.
 * Extraída de ArrayStore para resolver Feature Envy y mejorar la cohesión.
 * 
 * REFACTORIZACIÓN: Extract Class + Move Method
 * - Move Method: getElementSize() movido desde ArrayStore
 * - Extract Class: Nueva clase para responsabilidades de cálculo
 */
public class MemoryLayoutCalculator {
    private final MemoryArena arena;
    
    public MemoryLayoutCalculator(MemoryArena arena) {
        if (arena == null) {
            throw new IllegalArgumentException("MemoryArena cannot be null");
        }
        this.arena = arena;
    }
    
    /**
     * Calcula el tamaño de elemento de una estructura en memoria.
     * Método movido desde ArrayStore.getElementSize() para resolver Feature Envy.
     * 
     * @param structureAddr Dirección base de la estructura
     * @param headerSize Tamaño del header en bytes
     * @return Tamaño de cada elemento en bytes
     * @throws RuntimeException si la estructura está vacía
     * @throws InvalidAddressException si la dirección no es válida
     */
    public int calculateElementSize(MemoryAddress structureAddr, int headerSize) {
        validateAddress(structureAddr);
        
        // Obtener longitud desde el header (asumiendo offset 0)
        int length = arena.getInt(structureAddr);
        
        if (length == 0) {
            throw new RuntimeException("Cannot determine element size for empty structure");
        }
        
        // Calcular tamaño total y deducir tamaño de datos
        int totalSize = calculateTotalOccupiedSize(structureAddr);
        int dataSize = totalSize - headerSize;
        
        // Validar que los cálculos sean consistentes
        validateSizeCalculation(dataSize, length, structureAddr);
        
        return dataSize / length;
    }
    
    /**
     * Calcula la dirección de un elemento específico dentro de una estructura.
     * 
     * @param structureAddr Dirección base de la estructura
     * @param index Índice del elemento
     * @param elementSize Tamaño de cada elemento en bytes
     * @param headerSize Tamaño del header en bytes
     * @return Dirección del elemento solicitado
     */
    public MemoryAddress calculateElementAddress(MemoryAddress structureAddr, int index, 
                                                int elementSize, int headerSize) {
        validateAddress(structureAddr);
        
        if (index < 0) {
            throw new IllegalArgumentException("Index cannot be negative: " + index);
        }
        
        if (elementSize <= 0) {
            throw new IllegalArgumentException("Element size must be positive: " + elementSize);
        }
        
        int offset = headerSize + (index * elementSize);
        return structureAddr.add(offset);
    }
    
    /**
     * Calcula el tamaño total necesario para una estructura.
     * 
     * @param length Número de elementos
     * @param elementSize Tamaño de cada elemento en bytes
     * @param headerSize Tamaño del header en bytes
     * @return Tamaño total necesario en bytes
     */
    public int calculateTotalSize(int length, int elementSize, int headerSize) {
        if (length < 0) {
            throw new IllegalArgumentException("Length cannot be negative: " + length);
        }
        
        if (elementSize <= 0) {
            throw new IllegalArgumentException("Element size must be positive: " + elementSize);
        }
        
        if (headerSize < 0) {
            throw new IllegalArgumentException("Header size cannot be negative: " + headerSize);
        }
        
        return headerSize + (length * elementSize);
    }
    
    /**
     * Valida que una dirección tenga espacio suficiente para almacenar datos.
     * 
     * @param address Dirección a validar
     * @param sizeNeeded Tamaño necesario en bytes
     * @return true si hay espacio suficiente, false en caso contrario
     */
    public boolean hasEnoughSpace(MemoryAddress address, int sizeNeeded) {
        if (sizeNeeded < 0) {
            throw new IllegalArgumentException("Size needed cannot be negative: " + sizeNeeded);
        }
        
        if (address.isNull()) {
            return false;
        }
        
        return address.getAddress() + sizeNeeded <= arena.used();
    }
    
    /**
     * Calcula el tamaño total ocupado por una estructura desde su dirección base.
     * 
     * @param structureAddr Dirección base de la estructura
     * @return Tamaño total ocupado en bytes
     */
    public int calculateTotalOccupiedSize(MemoryAddress structureAddr) {
        validateAddress(structureAddr);
        return arena.used() - structureAddr.getAddress();
    }
    
    /**
     * Calcula el número máximo de elementos que caben en un espacio dado.
     * 
     * @param availableSpace Espacio disponible en bytes
     * @param elementSize Tamaño de cada elemento en bytes
     * @param headerSize Tamaño del header en bytes
     * @return Número máximo de elementos que caben
     */
    public int calculateMaxCapacity(int availableSpace, int elementSize, int headerSize) {
        if (availableSpace < headerSize) {
            return 0;
        }
        
        if (elementSize <= 0) {
            throw new IllegalArgumentException("Element size must be positive: " + elementSize);
        }
        
        return (availableSpace - headerSize) / elementSize;
    }
    
    /**
     * Verifica si un índice está dentro de los límites de una estructura.
     * 
     * @param structureAddr Dirección base de la estructura
     * @param index Índice a verificar
     * @param headerSize Tamaño del header en bytes
     * @return true si el índice es válido
     */
    public boolean isIndexValid(MemoryAddress structureAddr, int index, int headerSize) {
        try {
            int length = arena.getInt(structureAddr);
            return index >= 0 && index < length;
        } catch (Exception e) {
            return false;
        }
    }
    
    // ==================== MÉTODOS PRIVADOS ====================
    
    private void validateAddress(MemoryAddress address) {
        if (address.isNull()) {
            throw new InvalidAddressException(
                new PointerValidationContext(
                    address, 0, arena.used(), arena.capacity()
                )
            );
        }
        
        if (address.getAddress() < 0 || address.getAddress() >= arena.used()) {
            throw new InvalidAddressException(
                new PointerValidationContext(
                    address, 0, arena.used(), arena.capacity()
                )
            );
        }
    }
    
    private void validateSizeCalculation(int dataSize, int length, MemoryAddress structureAddr) {
        if (dataSize < 0) {
            throw new IllegalStateException(String.format(
                "Negative data size calculated for structure at %s: dataSize=%d, length=%d",
                structureAddr, dataSize, length
            ));
        }
        
        if (dataSize % length != 0) {
            throw new IllegalStateException(String.format(
                "Data size not divisible by length for structure at %s: dataSize=%d, length=%d",
                structureAddr, dataSize, length
            ));
        }
    }
    
    // ==================== GETTERS ====================
    
    public MemoryArena getArena() {
        return arena;
    }
    
    // ==================== MÉTODOS ESTÁTICOS ÚTILES ====================
    
    /**
     * Calcula el padding necesario para alinear una dirección.
     */
    public static int calculatePadding(int address, int alignment) {
        if (alignment <= 0) {
            return 0;
        }
        
        int remainder = address % alignment;
        return remainder == 0 ? 0 : alignment - remainder;
    }
    
    /**
     * Calcula una dirección alineada.
     */
    public static int calculateAlignedAddress(int address, int alignment) {
        int padding = calculatePadding(address, alignment);
        return address + padding;
    }
    
    /**
     * Calcula el waste de memoria debido al alignment.
     */
    public static int calculateAlignmentWaste(int originalSize, int alignedSize) {
        return alignedSize - originalSize;
    }
}
