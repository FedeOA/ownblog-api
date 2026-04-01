package com.github.sanchezih.ownblog.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.github.sanchezih.ownblog.dto.request.ComentarioRequestDTO;
import com.github.sanchezih.ownblog.dto.response.ComentarioResponseDTO;

public interface ComentarioService {

	ComentarioResponseDTO create(Long publicacionId, ComentarioRequestDTO requestDTO);

	Page<ComentarioResponseDTO> getAllComentariosByPublicacionId(Long publicacionId, Pageable pageable);

	ComentarioResponseDTO getById(Long publicacionId, Long comentarioId); // Para controllers

	ComentarioResponseDTO update(Long publicacionId, Long comentarioId, ComentarioRequestDTO requestDTO);

	void delete(Long publicacionId, Long comentarioId);
}