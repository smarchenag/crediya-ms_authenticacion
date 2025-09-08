package co.com.crediya.r2dbc.adapter;

import co.com.crediya.api.dto.TokenDTO;
import co.com.crediya.model.usuario.Usuario;
import co.com.crediya.model.usuario.dto.Login;
import co.com.crediya.model.usuario.dto.Token;
import co.com.crediya.model.usuario.gateways.UsuarioRepository;
import co.com.crediya.r2dbc.entity.UsuarioEntity;
import co.com.crediya.r2dbc.repository.UsuarioAdapterRepository;
import co.com.crediya.r2dbc.security.jwt.JwtProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

@Repository
@RequiredArgsConstructor
public class UsuarioAdapter implements UsuarioRepository {

    private final UsuarioAdapterRepository usuarioRepository;
    private final JwtProvider jwtProvider;
    private final PasswordEncoder passwordEncoder;

    @Override
    public Mono<Usuario> getUsuarioById(Long id) {
        return usuarioRepository.findById(id).map(this::entityToModel);
    }

    @Override
    public Mono<Usuario> saveUsuario(Usuario usuario) {
        UsuarioEntity usuarioEntity = this.modelToEntity(usuario);
        return usuarioRepository.save(usuarioEntity).map(usuarioEntity1 -> usuario);
    }

    @Override
    public Mono<Usuario> getUsuarioByCorreo(String correo) {
        return usuarioRepository.findUsuarioByCorreo(correo)
                .map(usuarioEntity -> Usuario.builder()
                        .id(usuarioEntity.getId())
                        .nombre(usuarioEntity.getNombre())
                        .apellido(usuarioEntity.getApellido())
                        .correoElectronico(usuarioEntity.getCorreoElectronico())
                        .password(usuarioEntity.getPassword())
                        .direccion(usuarioEntity.getDireccion())
                        .telefono(usuarioEntity.getTelefono())
                        .fechaNacimiento(usuarioEntity.getFechaNacimiento())
                        .salarioBase(usuarioEntity.getSalarioBase())
                        .build());
    }

    @Override
    public Mono<Usuario> registrarUsuario(Usuario usuario) {
        UsuarioEntity usuario1 = modelToEntity(usuario);
        return usuarioRepository.findUsuarioByCorreo(usuario.getCorreoElectronico())
                .flatMap(u -> Mono.<Usuario>error(new RuntimeException("Usuario ya existe")))
                .switchIfEmpty(
                        usuarioRepository.save(usuario1)
                                .map(this::entityToModel)
                );
        /*return usuarioRepository.findUsuarioByCorreo(usuario.getCorreoElectronico())
                .flatMap(validacion -> Mono.<Usuario>error(new RuntimeException("Usuario existente")))
                .switchIfEmpty(
                        Mono.defer(() ->
                                usuarioRepository.save(modelToEntity(usuario))
                                        .map(this::entityToModel)
                        )
                );*/
    }

    @Override
    public Mono<Token> login(Login login) {
        return usuarioRepository.findUsuarioByCorreo(login.getCorreo())
                .filter(usuarioEntity -> passwordEncoder.matches(login.getPassword(), usuarioEntity.getPassword()))
                .map(usuarioEntity -> new Token(jwtProvider.generateToken(usuarioEntity)))
                .switchIfEmpty(Mono.error(new Throwable("Bad credentials")));
    }

    public UsuarioEntity modelToEntity (Usuario usuario) {
        return UsuarioEntity.builder()
                .id(usuario.getId())
                .nombre(usuario.getNombre())
                .apellido(usuario.getApellido())
                .correoElectronico(usuario.getCorreoElectronico())
                .password(passwordEncoder.encode(usuario.getPassword()))
                .direccion(usuario.getDireccion())
                .telefono(usuario.getTelefono())
                .fechaNacimiento(usuario.getFechaNacimiento())
                .salarioBase(usuario.getSalarioBase())
                .documentoIdentidad(usuario.getDocumentoIdentidad())
                .idRol(1L)
                .build();
    }

    public Usuario entityToModel (UsuarioEntity usuarioEntity) {
        return Usuario.builder()
                .id(usuarioEntity.getId())
                .nombre(usuarioEntity.getNombre())
                .apellido(usuarioEntity.getApellido())
                .correoElectronico(usuarioEntity.getCorreoElectronico())
                .password(usuarioEntity.getPassword())
                .direccion(usuarioEntity.getDireccion())
                .telefono(usuarioEntity.getTelefono())
                .fechaNacimiento(usuarioEntity.getFechaNacimiento())
                .salarioBase(usuarioEntity.getSalarioBase())
                .build();
    }
}
