package models;

import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;

import play.data.binding.NoBinding;
import play.data.validation.Required;
import play.db.jpa.Model;

@Entity
public class Especialidade extends Model{

	@Required(message = "Informe o nome da especialidade")
	public String nome;
	public Integer ramal;
	@NoBinding
	@Enumerated(EnumType.STRING)
	public Status status;

	public Especialidade() {
		this.status = Status.ATIVO;
	}
}