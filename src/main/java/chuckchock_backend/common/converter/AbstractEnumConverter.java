package chuckchock_backend.common.converter;

import jakarta.persistence.AttributeConverter;

import java.util.Locale;

public abstract class AbstractEnumConverter<E extends Enum<E>> implements AttributeConverter<E, String> {
    private final Class<E> enumClass;

    protected AbstractEnumConverter(Class<E> enumClass) {
        this.enumClass = enumClass;
    }

    @Override
    public String convertToDatabaseColumn(E attribute) {
        return attribute == null ? null : attribute.name().toLowerCase(Locale.ROOT);
    }

    @Override
    public E convertToEntityAttribute(String dbData) {
        if (dbData == null) {
            return null;
        }
        return Enum.valueOf(enumClass, dbData.toUpperCase(Locale.ROOT));
    }
}
