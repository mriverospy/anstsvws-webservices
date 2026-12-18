package py.gov.mitic.antsv.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import py.gov.mitic.antsv.exceptions.NegocioException;
import py.gov.mitic.antsv.model.Nacionalidad;
import py.gov.mitic.antsv.repository.NacionalidadRepository;
import py.gov.mitic.antsv.service.NacionalidadValidacionService;

@Service
@RequiredArgsConstructor
public class NacionalidadValidacionServiceImpl implements NacionalidadValidacionService {
    private final NacionalidadRepository repository;

    @Override
    public String validar(String nacionalidad) {
        String valor = nacionalidad == null ? "" : nacionalidad.trim();
        return repository.findByDescripcionIgnoreCaseAndActivoTrue(valor)
                .map(Nacionalidad::getDescripcion)
                .orElseThrow(() -> new NegocioException(
                        "La nacionalidad '" + valor + "' no existe o no esta activa (evaluadoNacionalidad)"));
    }
}
