package com.hotelnova.dao;

import com.hotelnova.model.Usuario;
import java.util.List;
import java.util.Optional;

public interface UsuarioDAO {
    Usuario save(Usuario usuario);
    Optional<Usuario> findById(Long id);
    Optional<Usuario> findByUsername(String username);
    List<Usuario> findAll();
    boolean update(Usuario usuario);
    boolean toggleActivo(Long id, boolean activo);
    boolean delete(Long id);
}