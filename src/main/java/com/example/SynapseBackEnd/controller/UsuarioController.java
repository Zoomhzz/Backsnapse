package com.example.SynapseBackEnd.controller;

import com.example.SynapseBackEnd.config.JwtService;
import com.example.SynapseBackEnd.dto.LoginRequestDTO;
import com.example.SynapseBackEnd.dto.TokenResponseDTO;
import com.example.SynapseBackEnd.dto.UsuarioRequestDTO;
import com.example.SynapseBackEnd.dto.UsuarioResponseDTO;
import com.example.SynapseBackEnd.model.PerfilUsuario;
import com.example.SynapseBackEnd.model.UsuarioModel;
import com.example.SynapseBackEnd.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private UsuarioService usuarioService;

    // 1. Cadastro (todo usuário novo começa como ALUNO). Nunca devolve a senha.
    @PostMapping
    public ResponseEntity<UsuarioResponseDTO> cadastrar(@Valid @RequestBody UsuarioRequestDTO requestDTO) {
        UsuarioModel usuarioSalvo = usuarioService.cadastrarUsuario(requestDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(new UsuarioResponseDTO(usuarioSalvo));
    }

    // 2. Login: devolve o token e quem é o usuário (id, nome, e-mail e perfil),
    //    assim o front já sabe qual tela inicial mostrar.
    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequestDTO loginDTO) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(loginDTO.getEmail(), loginDTO.getSenha())
            );
            UsuarioModel usuario = usuarioService.buscarPorEmail(authentication.getName())
                    .orElseThrow(() -> new BadCredentialsException("Usuário não encontrado"));
            String tokenJwt = jwtService.generateToken(usuario);

            return ResponseEntity.ok(new TokenResponseDTO(
                    tokenJwt, "Bearer",
                    usuario.getId(), usuario.getNome(), usuario.getEmail(), usuario.getPerfil().name()
            ));
        } catch (BadCredentialsException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("mensagem", "E-mail ou senha inválidos."));
        }
    }

    // 3. Dados do usuário logado (qualquer perfil)
    @GetMapping("/me")
    public ResponseEntity<UsuarioResponseDTO> me(Authentication authentication) {
        UsuarioModel usuario = usuarioService.buscarPorEmail(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuário não encontrado"));
        return ResponseEntity.ok(new UsuarioResponseDTO(usuario));
    }

    // 4. Listar todos (Coordenador)
    @GetMapping
    public ResponseEntity<List<UsuarioResponseDTO>> listarTodos() {
        List<UsuarioResponseDTO> usuarios = usuarioService.listarTodos()
                .stream()
                .map(UsuarioResponseDTO::new)
                .toList();
        return ResponseEntity.ok(usuarios);
    }

    // 5. Buscar por e-mail (Coordenador)
    @GetMapping("/buscar-por-email")
    public ResponseEntity<UsuarioResponseDTO> buscarPorEmail(@RequestParam String email) {
        UsuarioModel usuario = usuarioService.buscarPorEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Nenhum usuário com esse e-mail."));
        return ResponseEntity.ok(new UsuarioResponseDTO(usuario));
    }

    // 6. Alterar perfil (Coordenador)
    @PatchMapping("/{id}/perfil")
    public ResponseEntity<UsuarioResponseDTO> alterarPerfil(
            @PathVariable Long id,
            @RequestParam PerfilUsuario novoPerfil,
            Authentication authentication) {

        UsuarioModel usuarioAtualizado = usuarioService.alterarPerfil(id, novoPerfil, authentication.getName());
        return ResponseEntity.ok(new UsuarioResponseDTO(usuarioAtualizado));
    }
}
