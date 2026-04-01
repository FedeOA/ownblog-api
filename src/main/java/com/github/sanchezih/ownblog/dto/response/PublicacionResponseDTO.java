package com.github.sanchezih.ownblog.dto.response;

public class PublicacionResponseDTO {

	private Long id;
	private String titulo;
	private String contenido;

	/*----------------------------------------------------------------------------*/

	public PublicacionResponseDTO() {
	}

	/*----------------------------------------------------------------------------*/

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getTitulo() {
		return titulo;
	}

	public void setTitulo(String titulo) {
		this.titulo = titulo;
	}

	public String getContenido() {
		return contenido;
	}

	public void setContenido(String contenido) {
		this.contenido = contenido;
	}

}
