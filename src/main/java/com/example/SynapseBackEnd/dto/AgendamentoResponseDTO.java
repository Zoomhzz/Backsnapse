package com.example.SynapseBackEnd.dto;

import com.example.SynapseBackEnd.model.AgendamentoModel;
import com.example.SynapseBackEnd.model.StatusAgendamento;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
@Builder
public class AgendamentoResponseDTO {
    private Long id;
    private String nomeUsuario;
    private String perfilUsuario;
    private String tipoRecurso; // "SALA", "LAB_MAKER" ou "EQUIPAMENTO"
    private Long recursoId;
    private String nomeRecurso;
    private LocalDate dataReserva;
    private LocalTime horaInicio;
    private LocalTime horaFim;
    private String intuito;
    private StatusAgendamento status;
    private String motivoRejeicao;

    public static AgendamentoResponseDTO fromEntity(AgendamentoModel a) {
        String tipo;
        Long recId;
        String recNome;
        if (a.getSala() != null) {
            tipo = "SALA";
            recId = a.getSala().getId();
            recNome = a.getSala().getNome();
        } else if (a.getEquipamento() != null) {
            tipo = "EQUIPAMENTO";
            recId = a.getEquipamento().getId();
            recNome = a.getEquipamento().getNome();
        } else {
            tipo = "LAB_MAKER";
            recId = a.getLabMaker().getId();
            recNome = a.getLabMaker().getNome();
        }

        return AgendamentoResponseDTO.builder()
                .id(a.getId())
                .nomeUsuario(a.getUsuario().getNome())
                .perfilUsuario(a.getUsuario().getPerfil().name())
                .tipoRecurso(tipo)
                .recursoId(recId)
                .nomeRecurso(recNome)
                .dataReserva(a.getDataReserva())
                .horaInicio(a.getHoraInicio())
                .horaFim(a.getHoraFim())
                .intuito(a.getMotivo())
                .status(a.getStatus())
                .motivoRejeicao(a.getMotivoRejeicao())
                .build();
    }
}