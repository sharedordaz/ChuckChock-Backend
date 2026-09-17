package chuckchock_backend.common.converter;

import java.util.Locale;
import jakarta.persistence.AttributeConverter;

public abstract class AbstractEnumConverter<E extends Enum<E>> 
    implements AttributeConverter<E, String>
{
    private final Class<E> enumClass;
    
    protected AbstractEnumConverter(Class<E> enumClass) {
        this.enumClass = enumClass;
    }

    @Override
    public String convertToDatabaseColumn(E attribute) {
        return attribute != null ? attribute.name().toLowerCase(Locale.ROOT) : null;
    }

    @Override
    public E convertToEntityAttribute(String dbData) {
        if (dbData == null) {
            return null;
        }
        try {
            return Enum.valueOf(enumClass, dbData.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Unknown database value: " + dbData + " for enum " + enumClass.getName(), e);
        }
    }

}
