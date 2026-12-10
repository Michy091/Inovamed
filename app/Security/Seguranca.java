package Security;

import controllers.Logins;
import models.Perfil;
import play.mvc.Before;
import play.mvc.Controller;

public class Seguranca extends Controller {

	// AUTENTICAÇÃO
	@Before
	static void auth() {
		if (!session.contains("usuarioLogado")) {
			flash.error("Restrito para usuários autenticados!");
			Logins.form();
		}
	}

	// AUTORIZAÇÃO (administrador)
	@Before
	static void verificarAdministrador() {
		String perfil = session.get("perfilUsuario");
		Administrador possuiAnotacaoAdministrador = getActionAnnotation(Administrador.class);
		if (possuiAnotacaoAdministrador != null && !Perfil.ADMIN.name().equals(perfil)) {
			forbidden("Acesso restrito aos administradores do sistema");
		}
	}

	// AUTORIZAÇÃO (médico só acessa a agenda e as próprias consultas)
	@Before
	static void verificarMedico() {
		if (!Perfil.MEDICO.name().equals(session.get("perfilUsuario"))) {
			return;
		}
		String controller = request.controller;
		String acao = request.actionMethod;

		boolean consultasPermitidas = "Consultas".equals(controller)
			&& ("agenda".equals(acao) || "listar".equals(acao) || "listarAjax".equals(acao)
				|| "detalhar".equals(acao) || "concluir".equals(acao));
		boolean home = "Application".equals(controller) && "index".equals(acao);

		if (!consultasPermitidas && !home) {
			forbidden("Médicos têm acesso apenas às suas consultas");
		}
	}
}