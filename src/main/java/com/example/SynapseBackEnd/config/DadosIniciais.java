package com.example.SynapseBackEnd.config;

import com.example.SynapseBackEnd.model.*;
import com.example.SynapseBackEnd.repository.EquipamentoRepository;
import com.example.SynapseBackEnd.repository.LabMakerRepository;
import com.example.SynapseBackEnd.repository.SalaRepository;
import com.example.SynapseBackEnd.repository.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Cria os dados iniciais quando o back-end sobe:
 *  - uma conta para cada perfil (Aluno, Professor e Coordenador);
 *  - algumas salas, recursos do LabMaker e equipamentos de exemplo (só se as tabelas estiverem vazias).
 *
 * Nada é apagado ou sobrescrito: se a conta ou os dados já existem, ficam como estão.
 * Para desligar, use synapse.dados-iniciais=false no application.properties.
 */
@Component
public class DadosIniciais implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DadosIniciais.class);

    private final UsuarioRepository usuarioRepository;
    private final SalaRepository salaRepository;
    private final LabMakerRepository labMakerRepository;
    private final EquipamentoRepository equipamentoRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${synapse.dados-iniciais:true}")
    private boolean ativo;

    @Value("${synapse.senha-contas-teste:Synapse@123}")
    private String senhaPadrao;

    public DadosIniciais(UsuarioRepository usuarioRepository, SalaRepository salaRepository,
                         LabMakerRepository labMakerRepository, EquipamentoRepository equipamentoRepository,
                         PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.salaRepository = salaRepository;
        this.labMakerRepository = labMakerRepository;
        this.equipamentoRepository = equipamentoRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (!ativo) return;

        criarUsuario("Rodrigo Alves", "aluno@synapse.com", PerfilUsuario.ALUNO);
        criarUsuario("Renan Souza", "professor@synapse.com", PerfilUsuario.PROFESSOR);
        criarUsuario("Ana Lima", "coordenador@synapse.com", PerfilUsuario.COORDENADOR);

        if (salaRepository.count() == 0) {
            criarSala("Sala de Informática", "Laboratório", 20, "Bloco A. 21 computadores, sendo 1 do professor.");
            criarSala("Laboratório de Química", "Laboratório", 15, "Bloco B. Aulas e experiências práticas.");
            criarSala("Sala de Reunião", "Reunião", 10, "Bloco Central. Encontros, debates e projetos.");
            criarSala("Auditório Principal", "Auditório", 120, "Bloco A. Palestras e apresentações.");
            log.info("[Synapse] Salas de exemplo criadas.");
        }

        if (labMakerRepository.count() == 0) {
            criarLabMaker("Impressora 3D", CategoriaLabMaker.IMPRESSORA_3D, "Impressão de protótipos e peças.");
            criarLabMaker("Sala de Gravação", CategoriaLabMaker.SALA_GRAVACAO, "Microfones, câmera e iluminação.");
            criarLabMaker("Computador de Edição", CategoriaLabMaker.COMPUTADOR, "PC para edição de vídeo e modelagem 3D.");
            log.info("[Synapse] Recursos do LabMaker de exemplo criados.");
        }

        if (equipamentoRepository.count() == 0) {
            criarEquipamento("Projetor", "Projetar videoaulas, slides e trabalhos para toda a turma.");
            criarEquipamento("Notebook", "Apoio nas aulas e apresentações.");
            criarEquipamento("Caixa de Som", "Áudio para apresentações e eventos.");
            log.info("[Synapse] Equipamentos de exemplo criados.");
        }
    }

    private void criarUsuario(String nome, String email, PerfilUsuario perfil) {
        if (usuarioRepository.existsByEmail(email)) return;
        UsuarioModel u = new UsuarioModel();
        u.setNome(nome);
        u.setEmail(email);
        u.setSenha(passwordEncoder.encode(senhaPadrao));
        u.setPerfil(perfil);
        usuarioRepository.save(u);
        log.info("[Synapse] Conta de teste criada: {} ({})", email, perfil);
    }

    private void criarSala(String nome, String tipo, int capacidade, String descricao) {
        SalaModel s = new SalaModel();
        s.setNome(nome);
        s.setTipo(tipo);
        s.setCapacidade(capacidade);
        s.setDescricao(descricao);
        s.setStatus(StatusSala.DISPONIVEL);
        salaRepository.save(s);
    }

    private void criarLabMaker(String nome, CategoriaLabMaker categoria, String descricao) {
        LabMakerModel r = new LabMakerModel();
        r.setNome(nome);
        r.setCategoria(categoria);
        r.setDescricao(descricao);
        r.setStatus(StatusLabMaker.DISPONIVEL);
        labMakerRepository.save(r);
    }

    private void criarEquipamento(String nome, String descricao) {
        EquipamentoModel e = new EquipamentoModel();
        e.setNome(nome);
        e.setDescricao(descricao);
        e.setStatus(StatusEquipamento.DISPONIVEL);
        equipamentoRepository.save(e);
    }
}
