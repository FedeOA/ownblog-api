package com.github.sanchezih.ownblog.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.github.sanchezih.ownblog.dto.request.PublicacionRequestDTO;
import com.github.sanchezih.ownblog.dto.response.PublicacionResponseDTO;
import com.github.sanchezih.ownblog.entity.Publicacion;

public interface PublicacionService {

	PublicacionResponseDTO create(PublicacionRequestDTO publicacionRequestDTO);

	PublicacionResponseDTO getById(Long id); // Para controllers

	Publicacion getEntityById(Long id); // Para uso interno

	Page<PublicacionResponseDTO> getAll(Pageable pageable);

	PublicacionResponseDTO update(PublicacionRequestDTO dto, Long id);

	void delete(Long id);
}
