package py.gov.mitic.antsv.repository;

import org.springframework.stereotype.Repository;
import py.gov.mitic.antsv.model.Rol;

import java.util.Optional;

@Repository
public interface RolRepository extends BaseRepository<Rol, Long> {

    Optional<Rol> findByCodigo(String codigo);
}
