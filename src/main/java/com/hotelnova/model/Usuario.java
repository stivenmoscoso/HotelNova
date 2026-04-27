package com.hotelnova.model;

import com.hotelnova.model.enums.RolUsuario;
import java.time.LocalDateTime;

public class Usuario {
    private Long id;
    private String username;
    private String passwordHash;
    private RolUsuario rol;
    private boolean isActivo;
    private LocalDateTime createdAt;

    public Usuario() {}

    public Usuario(String username, String passwordHash, RolUsuario rol) {
        this.username = username;
        this.passwordHash = passwordHash;
        this.rol = rol;
        this.isActivo = true;
        this.createdAt = LocalDateTime.now();
    }

    // Getters y Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public RolUsuario getRol() { return rol; }
    public void setRol(RolUsuario rol) { this.rol = rol; }

    public boolean isActivo() { return isActivo; }
    public void setActivo(boolean activo) { isActivo = activo; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}