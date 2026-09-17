package chuckchock_backend.common.converter;
import chuckchock_backend.common.enums.DocumentoTipo;
import jakarta.persistence.Converter;

@Converter (autoApply = true)
public class DocumentoTipoConverter extends AbstractEnumConverter<DocumentoTipo> {
    public DocumentoTipoConverter() {
        super(DocumentoTipo.class);
    }
    
}



