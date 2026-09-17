package chuckchock_backend.common.converter;
import chuckchock_backend.common.enums.PlataformaTipo;
import jakarta.persistence.Converter;

@Converter (autoApply = true)
public class PlataformaTipoConverter extends AbstractEnumConverter<PlataformaTipo> {
    public PlataformaTipoConverter() {
        super(PlataformaTipo.class);
    }
    
}
