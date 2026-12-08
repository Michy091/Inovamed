package dto;

import java.text.SimpleDateFormat;

import models.Consulta;

public class ConsultaDto {

public long id;
public String data;
public String horario;
public String paciente;
public String medico;

public ConsultaDto() {

}

public ConsultaDto(Consulta c) {
	this.id = c.id;
	this.data = c.data != null ? new SimpleDateFormat("dd/MM/yyyy").format(c.data) : "Não informada";
	this.horario = c.horario;
	this.paciente = c.paciente != null ? c.paciente.nome : "Não informado";
	this.medico = c.medico != null ? c.medico.nome : "Não informado";
}
	
}
