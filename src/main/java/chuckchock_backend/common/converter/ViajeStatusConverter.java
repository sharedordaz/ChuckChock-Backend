package chuckchock_backend.common.converter;
import chuckchock_backend.common.enums.ViajeStatus;
import jakarta.persistence.Converter;

@Converter (autoApply = true)
public class ViajeStatusConverter extends AbstractEnumConverter<ViajeStatus> {
    public ViajeStatusConverter() {
        super(ViajeStatus.class);
    }
    
}
