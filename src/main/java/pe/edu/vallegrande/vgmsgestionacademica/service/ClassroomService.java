package pe.edu.vallegrande.vgmsgestionacademica.service;

import pe.edu.vallegrande.vgmsgestionacademica.dto.classroom.ClassroomRequestDto;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface ClassroomService {

    List<Map<String, Object>> findAll(String level, Integer year);

    List<Map<String, Object>> findDeleted();

    Optional<Map<String, Object>> findById(Long id);

    Map<String, Object> create(ClassroomRequestDto dto);

    Optional<Map<String, Object>> update(Long id, ClassroomRequestDto dto);

    Optional<Map<String, Object>> delete(Long id);

    Optional<Map<String, Object>> restore(Long id);
}