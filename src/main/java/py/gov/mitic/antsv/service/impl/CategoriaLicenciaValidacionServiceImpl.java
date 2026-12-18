package py.gov.mitic.antsv.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import py.gov.mitic.antsv.dto.CategoriaLicenciaResponseDTO;
import py.gov.mitic.antsv.exceptions.NegocioException;
import py.gov.mitic.antsv.service.CatalogoCategoriaLicenciaService;
import py.gov.mitic.antsv.service.CategoriaLicenciaValidacionService;

import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

/**
 * Valida el dato 11 contra el catalogo cacheado: no hay consulta a la base por
 * recepcion.
 *
 * <p>La comparacion ignora espacios y mayusculas ({@code " par "} vale como
 * {@code PAR}) y devuelve el codigo canonico, para que en la base quede siempre
 * igual que en el catalogo.</p>
 */
@Service
@RequiredArgsConstructor
public class CategoriaLicenciaValidacionServiceImpl implements CategoriaLicenciaValidacionService {

    private final CatalogoCategoriaLicenciaService catalogo;

    @Override
    public String validar(String codigo) {
        List<CategoriaLicenciaResponseDTO> vigentes = catalogo.listarVigentes();

        // Intencional: con la tabla vacia se rechaza todo en lugar de aceptar cualquier
        // codigo, para que la falta de catalogo no pase desapercibida.
        if (vigentes == null || vigentes.isEmpty()) {
            throw new NegocioException(
                    "El catalogo de categorias de licencia no esta cargado en el servidor");
        }

        String normalizado = codigo == null ? "" : codigo.trim().toUpperCase(Locale.ROOT);

        return vigentes.stream()
                .map(CategoriaLicenciaResponseDTO::getCodigo)
                .filter(normalizado::equals)
                .findFirst()
                .orElseThrow(() -> new NegocioException(String.format(
                        "El codigo de categoria de licencia '%s' no es valido (codigoCategoriaLicencia). "
                                + "Valores permitidos: %s",
                        codigo,
                        vigentes.stream()
                                .map(CategoriaLicenciaResponseDTO::getCodigo)
                                .collect(Collectors.joining(", ")))));
    }
}
