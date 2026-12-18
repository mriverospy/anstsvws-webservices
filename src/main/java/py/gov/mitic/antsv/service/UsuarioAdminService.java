package py.gov.mitic.antsv.service;

import org.springframework.data.domain.Page;
import py.gov.mitic.antsv.dto.RolResponseDTO;
import py.gov.mitic.antsv.dto.UsuarioRequestDTO;
import py.gov.mitic.antsv.dto.UsuarioResponseDTO;

import java.util.List;

public interface UsuarioAdminService {
    List<RolResponseDTO> listarRoles();
    Page<UsuarioResponseDTO> listar(int pagina, int tamanio);
    UsuarioResponseDTO obtener(Long id);
    UsuarioResponseDTO crear(UsuarioRequestDTO request);
    UsuarioResponseDTO editar(Long id, UsuarioRequestDTO request);
    void desactivar(Long id);
}
