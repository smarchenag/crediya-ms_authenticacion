package co.com.crediya.model.usuario;
import co.com.crediya.model.rol.Rol;
import lombok.Builder;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
public class Usuario {

    private Long id;
    private String nombre;
    private String apellido;
    private String documentoIdentidad;
    private String telefono;
    private String direccion;
    private String correoElectronico;
    private String password;
    private Double salarioBase;
    private LocalDate fechaNacimiento;
    private Rol rol;
}
