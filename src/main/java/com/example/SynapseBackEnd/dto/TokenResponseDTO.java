package com.example.SynapseBackEnd.dto;

// Resposta do login: o token e quem é o usuário (o front usa nome e perfil para montar as telas)
public class TokenResponseDTO {

    private String token;
    private String tipo = "Bearer";
    private Long id;
    private String nome;
    private String email;
    private String perfil;

    public TokenResponseDTO(String token, String tipo) {
        this.token = token;
        this.tipo = tipo;
    }

    public TokenResponseDTO(String token, String tipo, Long id, String nome, String email, String perfil) {
        this.token = token;
        this.tipo = tipo;
        this.id = id;
        this.nome = nome;
        this.email = email;
        this.perfil = perfil;
    }

    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPerfil() { return perfil; }
    public void setPerfil(String perfil) { this.perfil = perfil; }
}
