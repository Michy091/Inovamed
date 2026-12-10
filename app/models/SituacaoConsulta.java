package models;

public enum SituacaoConsulta {
	AGENDADA("Agendada", "badge-agendada"),
	CONCLUIDA("Concluída", "badge-concluida"),
	CANCELADA("Cancelada", "badge-cancelada");

	private final String rotulo;
	private final String css;

	SituacaoConsulta(String rotulo, String css) {
		this.rotulo = rotulo;
		this.css = css;
	}

	public String getRotulo() { return rotulo; }
	public String getCss() { return css; }
}