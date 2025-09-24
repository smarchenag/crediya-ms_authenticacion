package co.com.crediya.r2dbc.repository;

import co.com.crediya.r2dbc.entity.UsuarioEntity;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Mono;

public interface UsuarioAdapterRepository extends ReactiveCrudRepository<UsuarioEntity,Long> {

    @Query("select * from usuario where correo_electronico = :correo")
    Mono<UsuarioEntity> findUsuarioByCorreo(String correo);

    @Query("select * from usuario where documento_identidad = :documento")
    Mono<UsuarioEntity> findUsuarioByDocumento(String documento);
}
