package controllers;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import Security.Seguranca;
import models.Consulta;
import models.Medico;
import models.Paciente;
import models.SituacaoConsulta;
import models.Status;
import play.mvc.Controller;
import play.mvc.With;

@With(Seguranca.class)
public class Application extends Controller {

	public static void index() {
		if ("MEDICO".equals(session.get("perfilUsuario"))) {
			Consultas.agenda();
		}

		Date hoje = inicioDoDia(0);
		Date amanha = inicioDoDia(1);

		long consultasHoje = Consulta.count(
			"status = ?1 and situacao = ?2 and data >= ?3 and data < ?4",
			Status.ATIVO, SituacaoConsulta.AGENDADA, hoje, amanha);
		long totalAgendadas = Consulta.count(
			"status = ?1 and situacao = ?2 and data >= ?3",
			Status.ATIVO, SituacaoConsulta.AGENDADA, hoje);
		long consultasAtrasadas = Consulta.count(
			"status = ?1 and situacao = ?2 and data < ?3",
			Status.ATIVO, SituacaoConsulta.AGENDADA, hoje);
		long totalPacientes = Paciente.count("status = ?1", Status.ATIVO);
		long totalMedicos = Medico.count("status = ?1", Status.ATIVO);

		List<Consulta> proximas = Consulta.find(
			"status = ?1 and situacao = ?2 and data >= ?3 order by data, horario",
			Status.ATIVO, SituacaoConsulta.AGENDADA, hoje).fetch(6);

		String saudacao = saudacao();
		String dataHoje = dataPorExtenso();

		render(saudacao, dataHoje, consultasHoje, totalAgendadas, consultasAtrasadas,
			totalPacientes, totalMedicos, proximas);
	}

	private static Date inicioDoDia(int diasAFrente) {
		Calendar cal = Calendar.getInstance();
		cal.set(Calendar.HOUR_OF_DAY, 0);
		cal.set(Calendar.MINUTE, 0);
		cal.set(Calendar.SECOND, 0);
		cal.set(Calendar.MILLISECOND, 0);
		cal.add(Calendar.DAY_OF_MONTH, diasAFrente);
		return cal.getTime();
	}

	private static String saudacao() {
		int hora = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
		if (hora < 12) return "Bom dia";
		if (hora < 18) return "Boa tarde";
		return "Boa noite";
	}

	private static String dataPorExtenso() {
		String texto = new SimpleDateFormat("EEEE, d 'de' MMMM 'de' yyyy", new Locale("pt", "BR"))
			.format(new Date());
		return texto.substring(0, 1).toUpperCase() + texto.substring(1);
	}
}