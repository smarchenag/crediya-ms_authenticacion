package co.com.crediya.api.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class RegisterDTO {
    private String nombre;
    private String apellido;
    private String correoElectronico;
    private String telefono;
    private String direccion;
    private Double salarioBase;
    private String password;
    private LocalDate fechaNacimiento;
    private String documentoIdentidad;
    private Long idRol;
}
