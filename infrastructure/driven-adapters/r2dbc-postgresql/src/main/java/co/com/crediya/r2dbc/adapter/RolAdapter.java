package co.com.crediya.r2dbc.adapter;

import co.com.crediya.model.rol.Rol;
import co.com.crediya.model.rol.gateways.RolRepository;
import co.com.crediya.r2dbc.repository.RolAdapterRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

@Repository
@RequiredArgsConstructor
public class RolAdapter implements RolRepository {

    private final RolAdapterRepository repository;

    @Override
    public Mono<Rol> getRolByName(String nombre) {
        return null;
    }

    @Override
    public Mono<Rol> getRolById(Long id) {
        return repository.findById(id).map(rolEntity -> Rol.builder()
                .id(rolEntity.getId())
                .nombre(rolEntity.getNombre())
                .descripcion(rolEntity.getDescripcion())
                .build());
    }
}
