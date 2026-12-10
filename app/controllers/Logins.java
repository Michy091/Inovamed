package controllers;

import models.Medico;
import models.Usuario;
import play.mvc.Controller;

public class Logins extends Controller{

	public static void form() {
		render();
	}

	public static void logar(String login, String senha) {
		play.Logger.info("LOGIN 1: tentativa de '%s'", login);
		checkAuthenticity();
		play.Logger.info("LOGIN 2: token ok");
		session.clear();

		Usuario usuario = Usuario.autenticar(login, senha);
		play.Logger.info("LOGIN 3: usuario = %s", usuario);
		if (usuario != null) {
			session.put("usuarioLogado", usuario.login);
			session.put("usuarioNome", usuario.nome);
			session.put("perfilUsuario", usuario.perfil.name());
			play.Logger.info("LOGIN 4: sessao gravada = %s", session.get("usuarioLogado"));
			flash.success("Login realizado com sucesso");
			Consultas.listar(null);
		}

		Medico medico = Medico.obterUsuario(login, senha);
		if (medico == null) {
			flash.error("Usuário ou senha inválido. Tente novamente!");
			flash.put("login", login);
			form();
		}

		session.put("usuarioLogado", medico.login);
		session.put("usuarioNome", medico.nome);
		session.put("perfilUsuario", medico.perfil.name());
		session.put("medicoId", medico.id.toString());
		flash.success("Login realizado com sucesso");
		Application.index();
	}
	public static void sair() {
		session.clear();
		flash.success("Sessão encerrada com sucesso.");
		form();
	}

	
}
