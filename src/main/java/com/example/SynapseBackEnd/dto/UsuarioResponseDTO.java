package com.example.SynapseBackEnd.dto;

import com.example.SynapseBackEnd.model.UsuarioModel;

// O que a API devolve sobre um usuário. Nunca inclui a senha.
public class UsuarioResponseDTO {

    private Long id;
    private String nome;
    private String email;
    private String perfil;

    public UsuarioResponseDTO(UsuarioModel usuario) {
        this.id = usuario.getId();
        this.nome = usuario.getNome();
        this.email = usuario.getEmail();
        this.perfil = usuario.getPerfil().name();
    }

    public Long getId() { return id; }
    public String getNome() { return nome; }
    public String getEmail() { return email; }
    public String getPerfil() { return perfil; }
}
