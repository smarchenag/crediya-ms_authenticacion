package co.com.crediya.r2dbc.adapter;

import co.com.crediya.model.exception.UsuarioExistenteException;
import co.com.crediya.model.rol.Rol;
import co.com.crediya.model.usuario.Usuario;
import co.com.crediya.model.usuario.dto.Login;
import co.com.crediya.model.usuario.dto.Token;
import co.com.crediya.model.usuario.gateways.UsuarioRepository;
import co.com.crediya.r2dbc.entity.UsuarioEntity;
import co.com.crediya.r2dbc.repository.UsuarioAdapterRepository;
import co.com.crediya.r2dbc.security.UsuarioDetails;
import co.com.crediya.r2dbc.security.jwt.JwtProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

@Repository
@RequiredArgsConstructor
public class UsuarioAdapter implements UsuarioRepository {

    private final UsuarioAdapterRepository usuarioRepository;
    private final RolAdapter rolAdapter;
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
                .flatMap(u -> Mono.<Usuario>error(
                        new UsuarioExistenteException("El correo: " + usuario1.getCorreoElectronico() + " Ya se encuentra en uso")))
                .switchIfEmpty(
                        usuarioRepository.save(usuario1)
                                .map(this::entityToModel)
                );
    }

    /*@Override
    public Mono<Token> login(Login login) {
        return usuarioRepository.findUsuarioByCorreo(login.getCorreo())
                .filter(usuarioEntity -> passwordEncoder.matches(login.getPassword(), usuarioEntity.getPassword()))
                .map(usuarioEntity -> new Token(jwtProvider.generateToken(usuarioEntity)))
                .switchIfEmpty(Mono.error(new Throwable("Bad credentials")));
    }*/

    @Override
    public Mono<Token> login(Login login) {
        return usuarioRepository.findUsuarioByCorreo(login.getCorreo())
                .flatMap(u -> {
                    Mono<Rol> rol = rolAdapter.getRolById(u.getIdRol());
                    return rol.map(rol1 -> Usuario.builder()
                            .nombre(u.getNombre())
                            .apellido(u.getApellido())
                            .correoElectronico(u.getCorreoElectronico())
                            .password(u.getPassword())
                            .fechaNacimiento(u.getFechaNacimiento())
                            .direccion(u.getDireccion())
                            .salarioBase(u.getSalarioBase())
                            .telefono(u.getTelefono())
                            .documentoIdentidad(u.getDocumentoIdentidad())
                            .rol(rol1)
                            .build());
                })
                .filter(user -> passwordEncoder.matches(login.getPassword(), user.getPassword()))
                .map(user -> {
                    UsuarioDetails usuarioDetails = new UsuarioDetails(user);
                    return new Token(jwtProvider.generateToken(usuarioDetails, user));
                })
                .switchIfEmpty(Mono.error(new Throwable("Bad credentials")));
    }

    @Override
    public Mono<Usuario> getUsuarioByDocumento(String documento) {
        return usuarioRepository.findUsuarioByDocumento(documento).map(this::entityToModel);
    }


    public UsuarioEntity modelToEntity (Usuario usuario) {
        return UsuarioEntity.builder()
                .nombre(usuario.getNombre())
                .apellido(usuario.getApellido())
                .correoElectronico(usuario.getCorreoElectronico())
                .password(passwordEncoder.encode(usuario.getPassword()))
                .direccion(usuario.getDireccion())
                .telefono(usuario.getTelefono())
                .fechaNacimiento(usuario.getFechaNacimiento())
                .salarioBase(usuario.getSalarioBase())
                .documentoIdentidad(usuario.getDocumentoIdentidad())
                .idRol(usuario.getRol().getId())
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
                .documentoIdentidad(usuarioEntity.getDocumentoIdentidad())
                .build();
    }

    public Mono<UserDetails> findUserDetailsByCorreo (String correo){
        return this.getUsuarioByCorreo(correo)
                .map(UsuarioDetails::new);
    }
}
