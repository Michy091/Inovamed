package jobs;

import play.jobs.*;

import java.util.Calendar;
import java.util.Date;
import java.util.List;
import models.*;

@OnApplicationStart
public class Inicializador extends Job {
	@Override
	public void doJob() {
		if (Especialidade.count() == 0) {
			criarEspecialidade("Cardiologia", 101);
			criarEspecialidade("Pediatria", 102);
			criarEspecialidade("Ortopedia", 103);
			criarEspecialidade("Clínica Geral", 104);
		}

		if (Usuario.count() == 0) {
			new Usuario("Administrador", "admin", "admin123", Perfil.ADMIN).save();
			new Usuario("Atendente", "atendente", "atend123", Perfil.ATENDENTE).save();
		}

		if (Medico.count() == 0) {
			criarMedico("DR. CARLOS MENDES", "carlos.mendes@inovamed.com", 1980, "1001/RN", "Cardiologia", "carlos", "carlos123");
			criarMedico("DRA. ANA PAULA SOUZA", "ana.souza@inovamed.com", 1985, "1002/RN", "Pediatria", "ana", "ana123");
			criarMedico("DR. ROBERTO LIMA", "roberto.lima@inovamed.com", 1978, "1003/RN", "Ortopedia", "roberto", "roberto123");
			criarMedico("DRA. MARIANA COSTA", "mariana.costa@inovamed.com", 1990, "1004/RN", "Clínica Geral", "mariana", "mariana123");
		}
		if (Paciente.count() == 0) {
			criarPaciente("MARIA OLIVEIRA", "maria@email.com", "111.222.333-44", "(84) 99999-0001");
			criarPaciente("JOÃO PEREIRA", "joao@email.com", "222.333.444-55", "(84) 99999-0002");
			criarPaciente("LUCIA FERNANDES", "lucia@email.com", "333.444.555-66", "(84) 99999-0003");
		}
		if (Consulta.count() == 0) {
			Medico carlos = Medico.find("login = ?1", "carlos").first();
			List<Paciente> ps = Paciente.findAll();
			criarConsulta(ps.get(0), carlos, -2, "09:00");  // atrasada: aparece em "Pendentes"
			criarConsulta(ps.get(1), carlos, 0, "10:00");   // hoje
			criarConsulta(ps.get(2), carlos, 0, "14:30");   // hoje
			criarConsulta(ps.get(0), carlos, 3, "08:30");   // próximas
		}
	}
	
	private void criarEspecialidade(String nome, Integer ramal) {
		Especialidade e = new Especialidade();
		e.nome = nome;
		e.ramal = ramal;
		e.save();
	}

	private void criarMedico(String nome, String email, int anoNascimento, String crm,
			String nomeEspecialidade, String login, String senha) {
		Especialidade esp = Especialidade.find("nome = ?1", nomeEspecialidade).first();

		Calendar cal = Calendar.getInstance();
		cal.set(anoNascimento, Calendar.JANUARY, 1, 0, 0, 0);
		Date nascimento = cal.getTime();

		Medico m = new Medico();
		m.nome = nome;
		m.email = email;
		m.nascimento = nascimento;
		m.crm = crm;
		m.especialidade = esp;
		m.login = login;
		m.definirSenha(senha);
		m.save();
	}
	private void criarPaciente(String nome, String email, String cpf, String telefone) {
		Paciente p = new Paciente();
		p.nome = nome;
		p.email = email;
		p.cpf = cpf;
		p.telefone = telefone;
		p.save();
	}

	private void criarConsulta(Paciente paciente, Medico medico, int diasAFrente, String horario) {
		Calendar cal = Calendar.getInstance();
		cal.set(Calendar.HOUR_OF_DAY, 0);
		cal.set(Calendar.MINUTE, 0);
		cal.set(Calendar.SECOND, 0);
		cal.set(Calendar.MILLISECOND, 0);
		cal.add(Calendar.DAY_OF_MONTH, diasAFrente);

		Consulta c = new Consulta();
		c.paciente = paciente;
		c.medico = medico;
		c.data = cal.getTime();
		c.horario = horario;
		c.save();
	}}