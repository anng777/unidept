package com.unihousing.repository;

import com.unihousing.model.Usuario;
import com.unihousing.model.TipoUsuario;
import java.util.Optional;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UsuarioRepository extends JpaRepository<Usuario, Integer>, JpaSpecificationExecutor<Usuario> {
    long countByTipoUsuario(TipoUsuario tipo);
    long countByActivo(boolean activo);
    long countByVerificado(boolean verificado);
    Optional<Usuario> findByEmailIgnoreCaseOrNombreUsuarioIgnoreCase(String email, String nombreUsuario);
    Optional<Usuario> findByNombreUsuarioIgnoreCase(String nombreUsuario);
    @Modifying
    @Query("update Usuario u set u.verificado = true where u.verificado = false")
    int verificarTodos();
    boolean existsByDni(String dni);
    boolean existsByEmailIgnoreCase(String email);
    boolean existsByNombreUsuarioIgnoreCase(String nombreUsuario);
}
