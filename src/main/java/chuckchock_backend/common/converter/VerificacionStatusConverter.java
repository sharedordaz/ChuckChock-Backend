package chuckchock_backend.common.converter;
import chuckchock_backend.common.enums.VerificacionStatus;
import jakarta.persistence.Converter;

@Converter (autoApply = true)
public class VerificacionStatusConverter extends AbstractEnumConverter<VerificacionStatus> {
    public VerificacionStatusConverter() {
        super(VerificacionStatus.class);
    }
    
}

