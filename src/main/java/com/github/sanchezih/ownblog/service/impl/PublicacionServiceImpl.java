package com.github.sanchezih.ownblog.service.impl;

import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.github.sanchezih.ownblog.dto.request.PublicacionRequestDTO;
import com.github.sanchezih.ownblog.dto.response.PublicacionResponseDTO;
import com.github.sanchezih.ownblog.entity.Publicacion;
import com.github.sanchezih.ownblog.exceptions.custom.ResourceNotFoundException;
import com.github.sanchezih.ownblog.repository.PublicacionRepository;
import com.github.sanchezih.ownblog.service.PublicacionService;

@Service
public class PublicacionServiceImpl implements PublicacionService {

	private final ModelMapper modelMapper;
	private final PublicacionRepository publicacionRepository;

	/*----------------------------------------------------------------------------*/

	public PublicacionServiceImpl(ModelMapper modelMapper, PublicacionRepository publicacionRepository) {
		this.modelMapper = modelMapper;
		this.publicacionRepository = publicacionRepository;
	}

	/*----------------------------------------------------------------------------*/

	@Override
	public PublicacionResponseDTO create(PublicacionRequestDTO publicacionRequestDTO) {
		Publicacion publicacionACrear = mapPublicacionRequestDTOToPublicacion(publicacionRequestDTO);
		Publicacion publicacionCreada = publicacionRepository.save(publicacionACrear);
		return mapPublicacionToPublicacionResponseDTO(publicacionCreada);
	}

	@Override
	public PublicacionResponseDTO getById(Long id) {
		Publicacion publicacion = getEntityById(id);
		return mapPublicacionToPublicacionResponseDTO(publicacion);
	}

	@Override
	public Publicacion getEntityById(Long id) {
		return publicacionRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Publicacion", "id", id));
	}

	@Override
	public Page<PublicacionResponseDTO> getAll(Pageable pageable) {
		return publicacionRepository.findAll(pageable).map(this::mapPublicacionToPublicacionResponseDTO);
	}

	@Override
	public PublicacionResponseDTO update(PublicacionRequestDTO publicacionRequestDTO, Long id) {

		Publicacion publicacion = getEntityById(id);

		publicacion.setTitulo(publicacionRequestDTO.getTitulo());
		publicacion.setContenido(publicacionRequestDTO.getContenido());

		Publicacion publicacionActualizada = publicacionRepository.save(publicacion);

		return mapPublicacionToPublicacionResponseDTO(publicacionActualizada);
	}

	/**
	 * 
	 */
	@Override
	public void delete(Long id) {
		Publicacion publicacionAEliminar = publicacionRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Publicacion", "id", id));
		publicacionRepository.delete(publicacionAEliminar);
	}

	/**
	 * 
	 * @param publicacionRequestDTO
	 * @return
	 */
	private Publicacion mapPublicacionRequestDTOToPublicacion(PublicacionRequestDTO publicacionRequestDTO) {
		Publicacion publicacion = modelMapper.map(publicacionRequestDTO, Publicacion.class);
		return publicacion;
	}

	/**
	 * 
	 * @param publicacion
	 * @return
	 */
	private PublicacionResponseDTO mapPublicacionToPublicacionResponseDTO(Publicacion publicacion) {
		PublicacionResponseDTO publicacionResponseDTO = modelMapper.map(publicacion, PublicacionResponseDTO.class);
		return publicacionResponseDTO;
	}
}
