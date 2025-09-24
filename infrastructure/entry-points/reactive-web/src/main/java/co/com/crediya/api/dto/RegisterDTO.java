package co.com.crediya.api.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class RegisterDTO {
    @NotBlank(message = "El nombre es obligatorio")
    private String nombre;
    @NotBlank(message = "El apellido es obligatorio")
    private String apellido;

    @NotBlank(message = "El correo electronico es obligatorio")
    @Email(message = "Debe incluir un formato de email válido")
    private String correoElectronico;
    private String telefono;
    private String direccion;

    @NotNull(message = "El salario es obligatorio")
    @Min(0)
    @Max(15000000)
    private Double salarioBase;
    private String password;
    private LocalDate fechaNacimiento;

    @NotBlank(message = "El documento de identidad es obligatorio")
    private String documentoIdentidad;

    private Long idRol;
}
