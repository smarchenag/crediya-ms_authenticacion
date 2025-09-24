package co.com.crediya.model.usuario.gateways;

import co.com.crediya.model.usuario.Usuario;
import co.com.crediya.model.usuario.dto.Login;
import co.com.crediya.model.usuario.dto.Token;
import reactor.core.publisher.Mono;

public interface UsuarioRepository {

    Mono<Usuario> getUsuarioById(Long id);
    Mono<Usuario> saveUsuario(Usuario usuario);
    Mono<Usuario> getUsuarioByCorreo(String correo);
    Mono<Usuario> registrarUsuario(Usuario usuario);
    Mono<Token> login (Login login);
    Mono<Usuario> getUsuarioByDocumento(String documento);
}
