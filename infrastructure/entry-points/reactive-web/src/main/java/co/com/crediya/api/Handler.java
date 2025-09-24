package co.com.crediya.api;

import co.com.crediya.api.dto.LoginDTO;
import co.com.crediya.api.dto.RegisterDTO;
import co.com.crediya.api.filter.RequestValidator;
import co.com.crediya.model.usuario.Usuario;
import co.com.crediya.model.usuario.dto.Login;
import co.com.crediya.model.usuario.dto.Token;
import co.com.crediya.r2dbc.UsuarioDetailsService;
import co.com.crediya.r2dbc.security.UsuarioDetails;
import co.com.crediya.usecase.register.RegisterUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;


@Component
@RequiredArgsConstructor
public class Handler {
    private final RegisterUseCase registerUseCase;
    private final UsuarioDetailsService service;
    private final RequestValidator validator;
    private final UsuarioDetailsService usuarioDetailsService;


    /*public Mono<ServerResponse> registrarUsuarioHandler(ServerRequest serverRequest) {
        Mono<RegisterDTO> registerDTOMono = serverRequest.bodyToMono(RegisterDTO.class);
        return registerDTOMono.map(registerDTO -> Usuario.builder()
                        .nombre(registerDTO.getNombre())
                        .apellido(registerDTO.getApellido())
                        .correoElectronico(registerDTO.getCorreoElectronico())
                        .password(registerDTO.getPassword())
                        .direccion(registerDTO.getDireccion())
                        .salarioBase(registerDTO.getSalarioBase())
                        .fechaNacimiento(registerDTO.getFechaNacimiento())
                        .telefono(registerDTO.getTelefono())
                        .documentoIdentidad(registerDTO.getDocumentoIdentidad())
                        .rol("ROLE_USER")
                        .build())
                .flatMap(usuario -> ServerResponse.ok().body(registerUseCase.registrarUsuario(usuario), Usuario.class));
//        return serverRequest.bodyToMono(Usuario.class)
//                .flatMap(usuario -> ServerResponse.ok().body(registerUseCase.registrarUsuario(usuario), Usuario.class));
    }*/

    /*public Mono<ServerResponse> registrarUsuarioHandler(ServerRequest serverRequest) {
        return serverRequest.bodyToMono(RegisterDTO.class)
                .flatMap(registerDTO ->
                        registerUseCase.consultarRolPorID(registerDTO.getIdRol())
                                .switchIfEmpty(Mono.error(new IllegalArgumentException("Id de rol invalido")))
                                .map(rolMono -> Usuario.builder()
                                        .nombre(registerDTO.getNombre())
                                        .apellido(registerDTO.getApellido())
                                        .correoElectronico(registerDTO.getCorreoElectronico())
                                        .documentoIdentidad(registerDTO.getDocumentoIdentidad())
                                        .telefono(registerDTO.getTelefono())
                                        .direccion(registerDTO.getDireccion())
                                        .salarioBase(registerDTO.getSalarioBase())
                                        .fechaNacimiento(registerDTO.getFechaNacimiento())
                                        .password(registerDTO.getPassword())
                                        .rol(rolMono)
                                        .build()))
                .flatMap(usuario -> registerUseCase.registrarUsuario(usuario))
                .flatMap(usuario -> ServerResponse.ok().bodyValue(usuario));
    }*/

    public Mono<ServerResponse> registrarUsuarioHandler(ServerRequest serverRequest) {
        return serverRequest.bodyToMono(RegisterDTO.class)
                .doOnNext(validator::validate)
                .flatMap(registerDTO ->
                        registerUseCase.consultarRolPorID(registerDTO.getIdRol())
                                .switchIfEmpty(Mono.error(new IllegalArgumentException("Id de rol invalido")))
                                .map(rolMono -> Usuario.builder()
                                        .nombre(registerDTO.getNombre())
                                        .apellido(registerDTO.getApellido())
                                        .correoElectronico(registerDTO.getCorreoElectronico())
                                        .documentoIdentidad(registerDTO.getDocumentoIdentidad())
                                        .telefono(registerDTO.getTelefono())
                                        .direccion(registerDTO.getDireccion())
                                        .salarioBase(registerDTO.getSalarioBase())
                                        .fechaNacimiento(registerDTO.getFechaNacimiento())
                                        .password(registerDTO.getPassword())
                                        .rol(rolMono)
                                        .build()))
                .flatMap(registerUseCase::registrarUsuario)
                .flatMap(usuario -> ServerResponse.ok().bodyValue(usuario));
    }

    public Mono<ServerResponse> loginUsuarioHandler(ServerRequest serverRequest) {
        Mono<LoginDTO> loginDTOMono = serverRequest.bodyToMono(LoginDTO.class);
        return loginDTOMono.map(loginDTO -> Login.builder()
                        .correo(loginDTO.getUsername())
                        .password(loginDTO.getPassword())
                        .build())
                .flatMap(login -> ServerResponse.ok().contentType(MediaType.APPLICATION_JSON).body(registerUseCase.loginUsuario(login), Token.class));
    }

    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public Mono<ServerResponse> findUsuarioByIdHandler (ServerRequest serverRequest) {
        Long id = Long.valueOf(serverRequest.pathVariable("idCliente"));
        return ServerResponse.ok().body(registerUseCase.consultarUsuarioPorId(id), Usuario.class);
    }

    /*@PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public Mono<ServerResponse> findUsuarioByDocumento (ServerRequest serverRequest) {
        String documento = serverRequest.pathVariable("documento");
        return ServerResponse.ok().body(registerUseCase.consultarUsuarioPorDocumento(documento), Usuario.class);
    }*/

    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public Mono<ServerResponse> findUsuarioByDocumento(ServerRequest serverRequest) {
        String documento = serverRequest.pathVariable("documento");
        System.out.println("[DEBUG] Documento recibido: " + documento);

        return ServerResponse.ok()
                .body(
                        registerUseCase.consultarUsuarioPorDocumento(documento)
                                .doOnNext(usuario -> System.out.println("[DEBUG] Usuario encontrado: " + usuario.getCorreoElectronico()))
                                .doOnError(err -> System.err.println("[ERROR] " + err.getMessage())),
                        Usuario.class
                );
    }
}
