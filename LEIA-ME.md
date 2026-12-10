# Synapse — Back-end (Spring Boot)

## Como rodar
1. Ligue o MySQL (usuário `root`, sem senha, como no `application.properties`).
2. Abra esta pasta no IntelliJ e rode `SynapseBackEndApplication`. Sobe em `http://localhost:8080`.
3. Na primeira vez ele cria o banco `Synapse`, as contas de teste e dados de exemplo.

## Contas de teste (criadas automaticamente)
| Perfil | E-mail | Senha |
|---|---|---|
| Aluno | aluno@synapse.com | Synapse@123 |
| Professor | professor@synapse.com | Synapse@123 |
| Coordenador | coordenador@synapse.com | Synapse@123 |

Para não criar essas contas: `synapse.dados-iniciais=false` no `application.properties`.

## O que mudou para a integração com o front
- **Login** (`POST /api/usuarios/login`) devolve `token`, `id`, `nome`, `email` e `perfil`.
- **Novo** `GET /api/usuarios/me`: dados do usuário logado.
- Respostas de usuário **não trazem mais a senha** (`UsuarioResponseDTO`).
- **Reserva de equipamentos**: `equipamentoId` no `POST /api/agendamentos`, conflito de horário
  e `GET /api/agendamentos/ocupados/equipamento/{id}?data=AAAA-MM-DD`. Aluno não reserva equipamento.
- Lab Maker inativo/indisponível não pode ser reservado.
- **Erros claros**: 404 (não encontrado), 409 (nome/e-mail repetido ou item com reservas), 400 (regra de negócio).
- **Chave do JWT** saiu do código e foi para o `application.properties` (`synapse.jwt.secret`).
- `config/DadosIniciais.java`: cria contas e dados de exemplo sem apagar nada.
