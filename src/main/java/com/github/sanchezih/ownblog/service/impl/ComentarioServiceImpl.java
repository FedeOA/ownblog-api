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
     * @param comentarioId
     * @param publicacionId
     * @return
     */
    @Override
    public ComentarioResponseDTO getById(Long publicacionId, Long comentarioId) {

        // 1. Intento traer el comentario asociado a la publicación
        return mapComentarioToComentarioResponseDTO(obtenerComentarioDePublicacion(publicacionId,comentarioId));
    }

    /**
     *
     */
    @Override
    public ComentarioResponseDTO update(Long publicacionId, Long comentarioId, ComentarioRequestDTO requestDTO) {

        // 1. Intento traer el comentario asociado a la publicación
        Comentario comentario = obtenerComentarioDePublicacion(publicacionId,comentarioId);

        // 2. Se actualiza el comentario
        comentario.setNombre(requestDTO.getNombre());
        comentario.setEmail(requestDTO.getEmail());
        comentario.setCuerpo(requestDTO.getCuerpo());

        Comentario comentarioActualizado = comentarioRepository.save(comentario);

        return mapComentarioToComentarioResponseDTO(comentarioActualizado);
    }

    @Override
    public void delete(Long publicacionId, Long comentarioId) {

        // 1. Intento traer el comentario asociado a la publicación
        Comentario comentario = obtenerComentarioDePublicacion(publicacionId,comentarioId);

        // 2. Se elimina el comentario
        comentarioRepository.delete(comentario);
    }

	/**
	 * @param comentarioId
	 * @param publicacionId
	 * @return
	 */
	private Comentario obtenerComentarioDePublicacion(Long publicacionId, Long comentarioId){

		// Valido si el comentario existe y esta relacionado con la publicacion
		return comentarioRepository.findByIdAndPublicacionId(comentarioId, publicacionId)
				.orElseThrow(() -> {
					// valido si existe
					validarExistencia(comentarioId);
					// si existe no pertenece a la publicacion
					return new BadRequestException(
							COMENTARIO_NO_PERTENECE
					);
				});
	}

    /**
     * @param comentarioId
     */
    private void validarExistencia(Long comentarioId) {
        if (comentarioRepository.findById(comentarioId).isEmpty()) {
            throw new ResourceNotFoundException("Comentario", "id", comentarioId);
        }
    }

	/**
	 *
	 * @param comentarioRequestDTO
	 * @return
	 */
	private Comentario mapComentarioRequestDTOToComentario(ComentarioRequestDTO comentarioRequestDTO) {
		return modelMapper.map(comentarioRequestDTO, Comentario.class);
	}

	/**
	 *
	 * @param comentario
	 * @return
	 */
	private ComentarioResponseDTO mapComentarioToComentarioResponseDTO(Comentario comentario) {
		ComentarioResponseDTO comentarioResponseDTO = modelMapper.map(comentario, ComentarioResponseDTO.class);
		comentarioResponseDTO.setPublicacionId(comentario.getPublicacion().getId());
		return comentarioResponseDTO;
	}

}
