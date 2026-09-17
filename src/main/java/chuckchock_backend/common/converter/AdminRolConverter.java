package chuckchock_backend.common.converter;
import chuckchock_backend.common.enums.AdminRol;
import jakarta.persistence.Converter;

@Converter (autoApply = true)
public class AdminRolConverter extends AbstractEnumConverter<AdminRol> {
    public AdminRolConverter() {
        super(AdminRol.class);
    }
    
}

