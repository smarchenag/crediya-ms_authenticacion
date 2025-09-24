package co.com.crediya.model.rol.gateways;

import co.com.crediya.model.rol.Rol;
import reactor.core.publisher.Mono;

public interface RolRepository {

    Mono<Rol> getRolByName (String nombre);
    Mono<Rol> getRolById (Long id);
}
