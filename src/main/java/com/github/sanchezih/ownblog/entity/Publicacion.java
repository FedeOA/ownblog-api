package com.github.sanchezih.ownblog.entity;

import java.util.HashSet;
import java.util.Set;

import com.fasterxml.jackson.annotation.JsonBackReference;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "publicacion", uniqueConstraints = {

		// No se permiten publicaciones con el mismo titulo y contenido.
		@UniqueConstraint(columnNames = { "titulo_publicacion", "contenido_publicacion" }) })

public class Publicacion {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id_publicacion")
	private Long id;

	@Column(name = "titulo_publicacion", nullable = false)
	private String titulo;

	@Column(name = "contenido_publicacion", nullable = false)
	private String contenido;

	/*
	 * @OneToMany con mappedBy = "publicacion": Indica que Comentario es el
	 * propietario de la relacion (la tabla comentario tiene la FK).
	 * 
	 * cascade = CascadeType.ALL: Todas las operaciones realizadas sobre Publicacion
	 * tambien se propagan a Comentario (persist, merge, remove, etc.).
	 * 
	 * orphanRemoval = true: Si se quita un comentario del Set, se elimina de la
	 * base automaticamente.
	 * 
	 * @JsonBackReference: junto con @JsonIgnore en el otro extremo, resuelve bien
	 * el problema de referencias ciclicas al serializar.
	 */
	@JsonBackReference
	@OneToMany( //
			mappedBy = "publicacion", //
			cascade = CascadeType.ALL, //
			orphanRemoval = true //
	)
	private Set<Comentario> comentarios = new HashSet<>();

	/*----------------------------------------------------------------------------*/

	/**
	 * Constructor por default, necesario para JPA. Si no esta, obtendriamos una
	 * JpaSystemException
	 */
	public Publicacion() {
	}

	public Publicacion(String titulo, String contenido) {
		this.titulo = titulo;
		this.contenido = contenido;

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

	public Set<Comentario> getComentarios() {
		return comentarios;
	}

	public void setComentarios(Set<Comentario> comentarios) {
		this.comentarios = comentarios;
	}

}
