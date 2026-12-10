package models;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.ManyToOne;

import play.data.binding.NoBinding;
import play.data.validation.Match;
import play.data.validation.MaxSize;
import play.data.validation.Required;
import play.db.jpa.Model;

@Entity
public class Consulta extends Model {

	@Required(message = "Selecione o paciente")
	@ManyToOne
	public Paciente paciente;

	@Required(message = "Selecione o médico")
	@ManyToOne
	public Medico medico;

	@Required(message = "Informe a data da consulta (dd/mm/aaaa)")
	public Date data;

	@Required(message = "Informe o horário da consulta")
	@Match(value = "^([01]\\d|2[0-3]):[0-5]\\d$", message = "Horário inválido. Use o formato hh:mm (ex.: 14:30)")
	public String horario;
	
	@NoBinding
	@Enumerated(EnumType.STRING)
	public Status status;
	
	@NoBinding
	@Enumerated(EnumType.STRING)
	public SituacaoConsulta situacao;
	
	@NoBinding
	@Column(length = 2000)
	@MaxSize(value = 2000, message = "As observações devem ter no máximo 2000 caracteres")
	public String observacoes;

	public Consulta() {
		this.status = Status.ATIVO;
		this.situacao = SituacaoConsulta.AGENDADA;
	}

	public boolean isAgendada() {
		return situacao == null || situacao == SituacaoConsulta.AGENDADA;
	}

	public String rotuloSituacao() {
		return (situacao == null ? SituacaoConsulta.AGENDADA : situacao).getRotulo();
	}

	public String cssSituacao() {
		return (situacao == null ? SituacaoConsulta.AGENDADA : situacao).getCss();
	}
}