package co.com.crediya.r2dbc;

import co.com.crediya.r2dbc.adapter.UsuarioAdapter;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.ReactiveUserDetailsService;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
public class UsuarioDetailsService implements ReactiveUserDetailsService {

    private final UsuarioAdapter usuarioAdapter;

    @Override
    public Mono<UserDetails> findByUsername(String username) {
        return usuarioAdapter.findUserDetailsByCorreo(username);
    }
}
