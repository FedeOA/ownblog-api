package com.github.sanchezih.ownblog.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.github.sanchezih.ownblog.dto.request.ComentarioRequestDTO;
import com.github.sanchezih.ownblog.dto.response.ComentarioResponseDTO;
import com.github.sanchezih.ownblog.service.ComentarioService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/publicaciones/{publicacionId}/comentarios")
@Tag(name = "Comentarios", description = "Controlador para gestionar Comentarios")
public class ComentarioController {

	private final ComentarioService comentarioService;

	/*----------------------------------------------------------------------------*/

	public ComentarioController(ComentarioService comentarioService) {
		this.comentarioService = comentarioService;
	}

	/*----------------------------------------------------------------------------*/

	@Operation(summary = "Crear un comentario")
	@PostMapping
	public ResponseEntity<ComentarioResponseDTO> create(@PathVariable Long publicacionId,
			@Valid @RequestBody ComentarioRequestDTO requestDTO) {
		ComentarioResponseDTO comentario = comentarioService.create(publicacionId, requestDTO);
		return ResponseEntity.status(HttpStatus.CREATED).body(comentario);
	}

	@Operation(summary = "Obtener un comentario")
	@GetMapping("/{comentarioId}")
	public ResponseEntity<ComentarioResponseDTO> getById(@PathVariable Long publicacionId,
			@PathVariable Long comentarioId) {
		ComentarioResponseDTO comentario = comentarioService.getById(publicacionId, comentarioId);
		return ResponseEntity.status(HttpStatus.OK).body(comentario);
	}

	@Operation(summary = "Obtener todos los comentarios de una publicacion")
	@GetMapping
	public ResponseEntity<Page<ComentarioResponseDTO>> getAll(@PathVariable Long publicacionId, Pageable pageable) {
		Page<ComentarioResponseDTO> comentarios = comentarioService.getAllComentariosByPublicacionId(publicacionId,
				pageable);
		return ResponseEntity.status(HttpStatus.OK).body(comentarios);
	}

	@Operation(summary = "Actualizar un comentario")
	@PutMapping("/{comentarioId}")
	public ResponseEntity<ComentarioResponseDTO> update(@PathVariable Long publicacionId,
			@PathVariable Long comentarioId, @Valid @RequestBody ComentarioRequestDTO requestDTO) {
		ComentarioResponseDTO comentario = comentarioService.update(publicacionId, comentarioId, requestDTO);
		return ResponseEntity.status(HttpStatus.OK).body(comentario);
	}

	@Operation(summary = "Eliminar un comentario")
	@DeleteMapping("/{comentarioId}")
	public ResponseEntity<Void> delete(@PathVariable Long publicacionId, @PathVariable Long comentarioId) {
		comentarioService.delete(publicacionId, comentarioId);
		return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
	}
}