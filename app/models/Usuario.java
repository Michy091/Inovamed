package models;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;

import Security.Senhas;
import play.data.validation.Required;
import play.db.jpa.Model;

@Entity
public class Usuario extends Model {

	@Required(message = "Informe o nome")
	public String nome;

	@Required(message = "Informe o login")
	@Column(unique = true)
	public String login;

	/** Hash PBKDF2 (ver Security.Senhas). Nunca guarda a senha pura. */
	public String senha;

	@Enumerated(EnumType.STRING)
	public Perfil perfil;

	@Enumerated(EnumType.STRING)
	public Status status;

	public Usuario() {
		this.status = Status.ATIVO;
	}

	public Usuario(String nome, String login, String senhaPura, Perfil perfil) {
		this();
		this.nome = nome;
		this.login = login;
		this.perfil = perfil;
		definirSenha(senhaPura);
	}

	public void definirSenha(String senhaPura) {
		this.senha = Senhas.gerar(senhaPura);
	}

	public static Usuario autenticar(String login, String senhaPura) {
		if (login == null || senhaPura == null) {
			return null;
		}
		Usuario u = Usuario.find("login = ?1 and status = ?2", login.trim(), Status.ATIVO).first();
		if (u == null) {
			return null;
		}
		return Senhas.conferir(senhaPura, u.senha) ? u : null;
	}
}