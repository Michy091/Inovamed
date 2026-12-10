package controllers;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import Security.Administrador;
import Security.Seguranca;
import dto.ConsultaDto;
import models.Consulta;
import models.Medico;
import models.Paciente;
import models.Perfil;
import models.SituacaoConsulta;
import models.Status;
import play.data.validation.Valid;
import play.mvc.Controller;
import play.mvc.With;

@With(Seguranca.class)
public class Consultas extends Controller {

	private static final int MAX_OBSERVACOES = 2000;

	// ---------- helpers ----------

	private static boolean ehMedico() {
		return Perfil.MEDICO.name().equals(session.get("perfilUsuario"));
	}

	private static Long meuMedicoId() {
		return Long.valueOf(session.get("medicoId"));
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

	private static Consulta buscarAtiva(Long id) {
		Consulta c = id == null ? null : (Consulta) Consulta.findById(id);
		if (c == null || c.status == Status.INATIVO) {
			notFound("Consulta não encontrada");
		}
		return c;
	}

	private static List<Paciente> pacientesAtivos() {
		return Paciente.find("status != ?1 order by nome", Status.INATIVO).fetch();
	}

	private static List<Medico> medicosAtivos() {
		return Medico.find("status != ?1 order by nome", Status.INATIVO).fetch();
	}

	// ---------- formulário ----------

	public static void form() {
		Consulta c = new Consulta();
		List<Paciente> pacientes = pacientesAtivos();
		List<Medico> medicos = medicosAtivos();
		render(c, pacientes, medicos);
	}

	public static void editar(Long id) {
		Consulta c = buscarAtiva(id);
		if (!c.isAgendada()) {
			flash.error("Só é possível editar consultas agendadas.");
			listar(null);
		}
		List<Paciente> pacientes = pacientesAtivos();
		List<Medico> medicos = medicosAtivos();
		renderTemplate("Consultas/form.html", c, pacientes, medicos);
	}

	public static void salvar(@Valid Consulta consulta) {
		if (consulta.id != null && !consulta.isAgendada()) {
			flash.error("Só é possível editar consultas agendadas.");
			listar(null);
		}

		boolean conflito = consulta.medico != null
			&& consulta.data != null
			&& consulta.horario != null
			&& Consulta.find(
				"status != ?1 and situacao != ?2 and medico = ?3 and data = ?4 and horario = ?5 and id != ?6",
				Status.INATIVO, SituacaoConsulta.CANCELADA, consulta.medico, consulta.data, consulta.horario,
				consulta.id == null ? 0L : consulta.id
			).fetch().size() > 0;

		if (conflito) {
			validation.addError("consulta.horario",
				"Este médico já tem uma consulta marcada nesse dia e horário.");
		}

		if (validation.hasErrors()) {
			Consulta c = consulta;
			List<Paciente> pacientes = pacientesAtivos();
			List<Medico> medicos = medicosAtivos();
			renderTemplate("Consultas/form.html", c, pacientes, medicos);
		}

		consulta.save();
		flash.success("Consulta salva com sucesso!");
		listar(null);
	}

	// ---------- listagens ----------

	public static void listar(String termo) {
		List<Consulta> consultas = consultar(termo);
		render(consultas, termo);
	}

	public static void listarAjax(String termo) {
		List<ConsultaDto> consultasDto = new ArrayList<ConsultaDto>();
		for (Consulta c : consultar(termo)) {
			consultasDto.add(new ConsultaDto(c));
		}
		renderJSON(consultasDto);
	}

	private static List<Consulta> consultar(String termo) {
		if (termo != null) {
			termo = termo.trim();
		}
		boolean semTermo = termo == null || termo.isEmpty();

		if (ehMedico() && semTermo) {
			return Consulta.find(
				"status != ?1 and medico.id = ?2 order by data, horario",
				Status.INATIVO, meuMedicoId()).fetch();
		} else if (ehMedico()) {
			return Consulta.find(
				"status != ?1 and medico.id = ?2 and lower(paciente.nome) like ?3 order by data, horario",
				Status.INATIVO, meuMedicoId(), "%" + termo.toLowerCase() + "%").fetch();
		} else if (semTermo) {
			return Consulta.find(
				"status != ?1 order by data, horario", Status.INATIVO).fetch();
		}
		return Consulta.find(
			"status != ?1 and (lower(paciente.nome) like ?2 or lower(medico.nome) like ?2) order by data, horario",
			Status.INATIVO, "%" + termo.toLowerCase() + "%").fetch();
	}

	// ---------- área do médico ----------

	public static void agenda() {
		if (!ehMedico()) {
			listar(null);
		}
		Long medicoId = meuMedicoId();
		Date hoje = inicioDoDia(0);
		Date amanha = inicioDoDia(1);

		List<Consulta> consultasHoje = Consulta.find(
			"status = ?1 and situacao = ?2 and medico.id = ?3 and data >= ?4 and data < ?5 order by horario",
			Status.ATIVO, SituacaoConsulta.AGENDADA, medicoId, hoje, amanha).fetch();

		List<Consulta> proximas = Consulta.find(
			"status = ?1 and situacao = ?2 and medico.id = ?3 and data >= ?4 order by data, horario",
			Status.ATIVO, SituacaoConsulta.AGENDADA, medicoId, amanha).fetch();

		List<Consulta> pendentes = Consulta.find(
			"status = ?1 and situacao = ?2 and medico.id = ?3 and data < ?4 order by data, horario",
			Status.ATIVO, SituacaoConsulta.AGENDADA, medicoId, hoje).fetch();

		render(consultasHoje, proximas, pendentes);
	}

	public static void detalhar(Long id) {
		Consulta consulta = buscarAtiva(id);
		if (ehMedico() && !consulta.medico.id.equals(meuMedicoId())) {
			forbidden("Você só pode ver as suas próprias consultas");
		}
		render(consulta);
	}

	public static void concluir(Long id, String observacoes) {
		if (!ehMedico()) {
			forbidden("Apenas médicos podem concluir consultas");
		}
		Consulta consulta = buscarAtiva(id);
		if (!consulta.medico.id.equals(meuMedicoId())) {
			forbidden("Você só pode concluir as suas próprias consultas");
		}
		if (!consulta.isAgendada()) {
			flash.error("Esta consulta não está mais agendada.");
			detalhar(id);
		}
		if (observacoes != null && observacoes.length() > MAX_OBSERVACOES) {
			flash.error("As observações devem ter no máximo " + MAX_OBSERVACOES + " caracteres.");
			detalhar(id);
		}

		consulta.situacao = SituacaoConsulta.CONCLUIDA;
		consulta.observacoes = (observacoes == null || observacoes.trim().isEmpty()) ? null : observacoes.trim();
		consulta.save();

		flash.success("Consulta concluída com sucesso!");
		agenda();
	}

	// ---------- atendente / administrador ----------

	public static void cancelar(Long id) {
		Consulta consulta = buscarAtiva(id);
		if (!consulta.isAgendada()) {
			flash.error("Só é possível cancelar consultas agendadas.");
			listar(null);
		}
		consulta.situacao = SituacaoConsulta.CANCELADA;
		consulta.save();
		flash.success("Consulta cancelada.");
		listar(null);
	}

	@Administrador
	public static void remover(Long id) {
		Consulta p = Consulta.findById(id);
		if (p == null) {
			flash.error("Consulta não encontrada.");
			listar(null);
		}
		p.status = Status.INATIVO;
		p.save();
		flash.success("Consulta removida com sucesso!");
		listar(null);
	}
}