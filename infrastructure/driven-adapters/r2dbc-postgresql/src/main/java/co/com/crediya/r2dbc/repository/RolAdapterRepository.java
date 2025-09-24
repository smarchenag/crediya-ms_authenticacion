package co.com.crediya.r2dbc.repository;

import co.com.crediya.r2dbc.entity.RolEntity;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;

public interface RolAdapterRepository extends ReactiveCrudRepository<RolEntity,Long> {
}
