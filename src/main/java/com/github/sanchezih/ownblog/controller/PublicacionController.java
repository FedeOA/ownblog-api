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

import com.github.sanchezih.ownblog.dto.request.PublicacionRequestDTO;
import com.github.sanchezih.ownblog.dto.response.PublicacionResponseDTO;
import com.github.sanchezih.ownblog.service.PublicacionService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/publicaciones")
@Tag(name = "Publicaciones", description = "Controlador para gestionar Publicaciones")
public class PublicacionController {

	private final PublicacionService publicacionService;

	/*----------------------------------------------------------------------------*/

	public PublicacionController(PublicacionService publicacionService) {
		this.publicacionService = publicacionService;
	}

	/*----------------------------------------------------------------------------*/

	@Operation(summary = "Crear una publicacion")
	@PostMapping
	public ResponseEntity<PublicacionResponseDTO> create(
			@Valid @RequestBody PublicacionRequestDTO publicacionRequestDTO) {
		PublicacionResponseDTO publicacionCreada = publicacionService.create(publicacionRequestDTO);
		return ResponseEntity.status(HttpStatus.CREATED).body(publicacionCreada);

	}

	@Operation(summary = "Obtener una publicacion")
	@GetMapping("/{id}")
	public ResponseEntity<PublicacionResponseDTO> getById(@PathVariable(name = "id") Long publicacionId) {
		PublicacionResponseDTO publicacion = publicacionService.getById(publicacionId);
		return ResponseEntity.status(HttpStatus.OK).body(publicacion);
	}

	@Operation(summary = "Obtener todas las publicaciones existentes al momento")
	@GetMapping
	public ResponseEntity<Page<PublicacionResponseDTO>> getAll(Pageable pageable) {
		Page<PublicacionResponseDTO> publicaciones = publicacionService.getAll(pageable);
		return ResponseEntity.status(HttpStatus.OK).body(publicaciones);
	}

	@Operation(summary = "Actualizar una publicacion")
	@PutMapping("/{id}")
	public ResponseEntity<PublicacionResponseDTO> update(
			@Valid @RequestBody PublicacionRequestDTO publicacionRequestDTO,
			@PathVariable(name = "id") Long idPublicacion) {
		PublicacionResponseDTO publicacion = publicacionService.update(publicacionRequestDTO, idPublicacion);
		return ResponseEntity.status(HttpStatus.OK).body(publicacion);
	}

	@Operation(summary = "Eliminar una publicacion")
	@DeleteMapping("/{id}")
	public ResponseEntity<Void> delete(@PathVariable(name = "id") Long idPublicacion) {
		publicacionService.delete(idPublicacion);
		return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
	}

}
