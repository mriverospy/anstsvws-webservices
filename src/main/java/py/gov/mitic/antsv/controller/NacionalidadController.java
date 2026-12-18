package py.gov.mitic.antsv.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import py.gov.mitic.antsv.dto.common.ApiResponse;
import py.gov.mitic.antsv.model.Nacionalidad;
import py.gov.mitic.antsv.repository.NacionalidadRepository;

import java.util.List;

@RestController
@RequestMapping("/api/v1/nacionalidades")
@RequiredArgsConstructor
@Tag(name = "Nacionalidades", description = "Catalogo de nacionalidades aceptadas")
public class NacionalidadController {
    private final NacionalidadRepository repository;

    @GetMapping
    @Operation(summary = "Listar las nacionalidades vigentes")
    public ResponseEntity<ApiResponse<List<String>>> listar() {
        return ResponseEntity.ok(ApiResponse.ok(repository.findAllByActivoTrueOrderByDescripcionAsc()
                .stream().map(Nacionalidad::getDescripcion).toList()));
    }
}
