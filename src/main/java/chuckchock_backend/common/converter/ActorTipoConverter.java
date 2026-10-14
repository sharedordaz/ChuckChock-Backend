package chuckchock_backend.common.converter;

import chuckchock_backend.common.enums.ActorTipo;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class ActorTipoConverter extends AbstractEnumConverter<ActorTipo> {
    public ActorTipoConverter() {
        super(ActorTipo.class);
    }
}