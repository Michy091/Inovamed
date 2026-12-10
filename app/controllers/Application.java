package controllers;

import Security.Seguranca;
import play.mvc.Controller;
import play.mvc.With;

@With(Seguranca.class)
public class Application extends Controller {

	public static void index() {
		if ("MEDICO".equals(session.get("perfilUsuario"))) {
			Consultas.agenda();
		}
		render();
	}
}