package com.example.FennixCommerceJavaAssignment.config;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.UUID;

@Converter(autoApply = false)
public class UuidConverter implements AttributeConverter<UUID, byte[]> {
    
    private static final Logger logger = LoggerFactory.getLogger(UuidConverter.class);
    
    @Override
    public byte[] convertToDatabaseColumn(UUID uuid) {
        if (uuid == null) {
            return null;
        }
        try {
            ByteBuffer bb = ByteBuffer.wrap(new byte[16]);
            bb.order(ByteOrder.BIG_ENDIAN);
            bb.putLong(uuid.getMostSignificantBits());
            bb.putLong(uuid.getLeastSignificantBits());
            return bb.array();
        } catch (Exception e) {
            logger.error("Error converting UUID to byte array: {}", uuid, e);
            throw new RuntimeException("Failed to convert UUID to byte array", e);
        }
    }
    
    @Override
    public UUID convertToEntityAttribute(byte[] bytes) {
        if (bytes == null) {
            return null;
        }
        if (bytes.length != 16) {
            logger.warn("Invalid byte array length for UUID conversion: expected 16, got {}", bytes.length);
            return null;
        }
        try {
            ByteBuffer bb = ByteBuffer.wrap(bytes);
            bb.order(ByteOrder.BIG_ENDIAN);
            long mostSignificantBits = bb.getLong();
            long leastSignificantBits = bb.getLong();
            return new UUID(mostSignificantBits, leastSignificantBits);
        } catch (Exception e) {
            logger.error("Error converting byte array to UUID", e);
            throw new RuntimeException("Failed to convert byte array to UUID", e);
        }
    }
}

