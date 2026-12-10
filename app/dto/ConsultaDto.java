package dto;

import java.text.SimpleDateFormat;

import models.Consulta;

public class ConsultaDto {

	public long id;
	public String data;
	public String horario;
	public String paciente;
	public String medico;
	public String situacao;
	public String situacaoCss;
	public boolean agendada;

	public ConsultaDto() {
	}

	public ConsultaDto(Consulta c) {
		this.id = c.id;
		this.data = c.data != null ? new SimpleDateFormat("dd/MM/yyyy").format(c.data) : "Não informada";
		this.horario = c.horario;
		this.paciente = c.paciente != null ? c.paciente.nome : "Não informado";
		this.medico = c.medico != null ? c.medico.nome : "Não informado";
		this.situacao = c.rotuloSituacao();
		this.situacaoCss = c.cssSituacao();
		this.agendada = c.isAgendada();
	}
}