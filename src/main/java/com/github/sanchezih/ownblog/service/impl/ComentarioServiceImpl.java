package com.github.sanchezih.ownblog.service.impl;

import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.github.sanchezih.ownblog.dto.request.ComentarioRequestDTO;
import com.github.sanchezih.ownblog.dto.response.ComentarioResponseDTO;
import com.github.sanchezih.ownblog.entity.Comentario;
import com.github.sanchezih.ownblog.entity.Publicacion;
import com.github.sanchezih.ownblog.exceptions.custom.BadRequestException;
import com.github.sanchezih.ownblog.exceptions.custom.ResourceNotFoundException;
import com.github.sanchezih.ownblog.repository.ComentarioRepository;
import com.github.sanchezih.ownblog.service.ComentarioService;
import com.github.sanchezih.ownblog.service.PublicacionService;

@Service
public class ComentarioServiceImpl implements ComentarioService {

	private static final String COMENTARIO_NO_PERTENECE = "El comentario no pertenece a la publicacion";

	private final ModelMapper modelMapper;
	private final ComentarioRepository comentarioRepository;
	private final PublicacionService publicacionService;

	/*----------------------------------------------------------------------------*/

	public ComentarioServiceImpl(ModelMapper modelMapper, ComentarioRepository comentarioRepository,
			PublicacionService publicacionService) {
		this.modelMapper = modelMapper;
		this.comentarioRepository = comentarioRepository;
		this.publicacionService = publicacionService;
	}

	/*----------------------------------------------------------------------------*/

	@Override
	public ComentarioResponseDTO create(Long publicacionId, ComentarioRequestDTO comentarioRequestDTO) {
		Publicacion publicacion = publicacionService.getEntityById(publicacionId);
		Comentario comentario = mapComentarioRequestDTOToComentario(comentarioRequestDTO);
		comentario.setPublicacion(publicacion);
		Comentario comentarioGuardado = comentarioRepository.save(comentario);
		return mapComentarioToComentarioResponseDTO(comentarioGuardado);
	}

	@Override
	public Page<ComentarioResponseDTO> getAllComentariosByPublicacionId(Long publicacionId, Pageable pageable) {

		// Se valida que exista la publicacion
		publicacionService.getEntityById(publicacionId);

		return comentarioRepository.findByPublicacionId(publicacionId, pageable)
				.map(this::mapComentarioToComentarioResponseDTO);
	}

	/**
	 * Obtiene un comentario asociado a una publicación.
	 *
	 * @param publicacionId identificador de la publicación
	 * @param comentarioId identificador del comentario
	 * @return DTO con los datos del comentario
	 * @throws ResourceNotFoundException si el comentario no existe
	 * @throws BadRequestException si el comentario existe pero no pertenece a la publicación
	 */
	@Override
	public ComentarioResponseDTO getById(Long publicacionId, Long comentarioId) {
		return mapComentarioToComentarioResponseDTO(obtenerComentarioDePublicacion(publicacionId, comentarioId));
	}

	/**
	 * Actualiza un comentario existente asociado a una publicación.
	 *
	 * @param publicacionId identificador de la publicación
	 * @param comentarioId identificador del comentario
	 * @param requestDTO datos nuevos para actualizar el comentario
	 * @return DTO con los datos del comentario actualizado
	 * @throws ResourceNotFoundException si el comentario no existe
	 * @throws BadRequestException si el comentario existe pero no pertenece a la publicación
	 */
	@Override
	public ComentarioResponseDTO update(Long publicacionId, Long comentarioId, ComentarioRequestDTO requestDTO) {
		Comentario comentario = obtenerComentarioDePublicacion(publicacionId, comentarioId);

		comentario.setNombre(requestDTO.getNombre());
		comentario.setEmail(requestDTO.getEmail());
		comentario.setCuerpo(requestDTO.getCuerpo());

		Comentario comentarioActualizado = comentarioRepository.save(comentario);
		return mapComentarioToComentarioResponseDTO(comentarioActualizado);
	}

	/**
	 * Elimina un comentario asociado a una publicación.
	 *
	 * @param publicacionId identificador de la publicación
	 * @param comentarioId identificador del comentario
	 * @throws ResourceNotFoundException si el comentario no existe
	 * @throws BadRequestException si el comentario existe pero no pertenece a la publicación
	 */
	@Override
	public void delete(Long publicacionId, Long comentarioId) {
		Comentario comentario = obtenerComentarioDePublicacion(publicacionId, comentarioId);
		comentarioRepository.delete(comentario);
	}

	/**
	 * Obtiene un comentario validando su existencia y relación con la publicación.
	 *
	 * @param publicacionId identificador de la publicación
	 * @param comentarioId identificador del comentario
	 * @return el comentario si existe y pertenece a la publicación
	 * @throws ResourceNotFoundException si el comentario no existe
	 * @throws BadRequestException si el comentario existe pero no pertenece a la publicación
	 */
	private Comentario obtenerComentarioDePublicacion(Long publicacionId, Long comentarioId) {
		return comentarioRepository.findByIdAndPublicacionId(comentarioId, publicacionId)
				.orElseThrow(() -> {
					validarExistencia(comentarioId);
					return new BadRequestException(COMENTARIO_NO_PERTENECE);
				});
	}

	/**
	 * Valida que un comentario exista en la base de datos.
	 *
	 * @param comentarioId identificador del comentario
	 * @throws ResourceNotFoundException si el comentario no existe
	 */
	private void validarExistencia(Long comentarioId) {
		if (comentarioRepository.findById(comentarioId).isEmpty()) {
			throw new ResourceNotFoundException("Comentario", "id", comentarioId);
		}
	}

	/**
	 * Convierte un DTO de request en una entidad Comentario.
	 *
	 * @param comentarioRequestDTO datos del comentario en formato DTO
	 * @return entidad Comentario
	 */
	private Comentario mapComentarioRequestDTOToComentario(ComentarioRequestDTO comentarioRequestDTO) {
		return modelMapper.map(comentarioRequestDTO, Comentario.class);
	}

	/**
	 * Convierte una entidad Comentario en un DTO de respuesta.
	 *
	 * @param comentario entidad Comentario
	 * @return DTO con los datos del comentario, incluyendo el id de la publicación
	 */
	private ComentarioResponseDTO mapComentarioToComentarioResponseDTO(Comentario comentario) {
		ComentarioResponseDTO comentarioResponseDTO = modelMapper.map(comentario, ComentarioResponseDTO.class);
		comentarioResponseDTO.setPublicacionId(comentario.getPublicacion().getId());
		return comentarioResponseDTO;
	}

}
