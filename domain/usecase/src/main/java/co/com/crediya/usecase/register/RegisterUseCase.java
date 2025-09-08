package co.com.crediya.usecase.register;

import co.com.crediya.model.usuario.Usuario;
import co.com.crediya.model.usuario.dto.Login;
import co.com.crediya.model.usuario.dto.Token;
import co.com.crediya.model.usuario.gateways.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@RequiredArgsConstructor
public class RegisterUseCase {

    private final UsuarioRepository usuarioRepository;

    public Mono<Usuario> registrarUsuario(Usuario usuario) {
        return usuarioRepository.registrarUsuario(usuario);
    }

    public Mono<Token> loginUsuario (Login login) {
        return usuarioRepository.login(login);
    }

    public Mono<Usuario> consultarUsuarioPorId(Long id) {
        return usuarioRepository.getUsuarioById(id);
    }
}
