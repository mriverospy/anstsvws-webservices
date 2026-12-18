package py.gov.mitic.antsv.security;

import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;
import py.gov.mitic.antsv.exceptions.RecursoNoEncontradoException;
import py.gov.mitic.antsv.model.LogTransmisionPsicofisica;
import py.gov.mitic.antsv.repository.UsuarioRepository;
import py.gov.mitic.antsv.util.TextoUtil;

import java.util.List;
import java.util.Optional;

/**
 * Alcance por fila de las consultas del modulo psicofisico.
 *
 * <p>Regla: si el usuario autenticado tiene {@code usuario.codigo_epsm} cargado, solo
 * ve lo de su EPSM, sin importar que roles tenga. Si no lo tiene (funcionario de la
 * ANTSV), ve todo. El permiso decide <b>si</b> puede consultar; este componente decide
 * <b>que filas</b>.</p>
 *
 * <p>Como el alcance depende del dato del usuario y no del rol, una EPSM puede tener
 * N cuentas con perfiles distintos (consulta, auditoria, transmision) y todas quedan
 * acotadas a la misma empresa.</p>
 */
@Component
@RequiredArgsConstructor
public class AlcanceEpsm {

    private final UsuarioRepository usuarioRepository;

    /** EPSM a la que esta acotado el usuario actual; vacio si puede ver todas. */
    public Optional<String> epsmRestringida() {
        return UsuarioActual.principal()
                .map(UsuarioPrincipal::getCodigoEpsm)
                .filter(codigo -> !TextoUtil.estaVacio(codigo))
                .map(String::trim);
    }

    public boolean estaRestringido() {
        return epsmRestringida().isPresent();
    }

    /**
     * Para filtros de resultados: si el usuario esta acotado, se ignora lo que haya
     * pedido y se usa su propia EPSM.
     */
    public String codigoParaFiltro(String codigoSolicitado) {
        return epsmRestringida().orElse(codigoSolicitado);
    }

    /**
     * Para detalle y descarga. Si el registro es de otra EPSM responde 404 y no 403,
     * para no confirmar que el identificador existe.
     */
    public void verificar(String codigoEpsmDelRegistro, String recurso, Object identificador) {
        epsmRestringida().ifPresent(propia -> {
            if (!propia.equalsIgnoreCase(codigoEpsmDelRegistro)) {
                throw new RecursoNoEncontradoException(recurso, identificador);
            }
        });
    }

    /**
     * Para el log de transmisiones: una EPSM ve los intentos hechos con sus propias
     * cuentas. No se filtra por la columna {@code codigo_epsm} del log porque en los
     * intentos rechazados puede venir vacia (JSON mal formado) o traer el codigo de
     * otra empresa (intento de suplantacion), y en ambos casos la EPSM igual debe ver
     * su propio intento.
     *
     * @return {@code null} si el usuario no esta acotado; Spring Data lo descarta.
     */
    public Specification<LogTransmisionPsicofisica> sobreLogs() {
        return epsmRestringida()
                .map(this::intentosDeLaEpsm)
                .orElse(null);
    }

    private Specification<LogTransmisionPsicofisica> intentosDeLaEpsm(String codigoEpsm) {
        List<String> cuentas = usuarioRepository.buscarUsernamesPorEpsm(codigoEpsm);
        return (root, query, cb) -> cuentas.isEmpty()
                ? cb.disjunction()
                : root.get("usuario").in(cuentas);
    }
}
