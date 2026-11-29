package pe.edu.vallegrande.vgmsgestionacademica.service.impl;
import pe.edu.vallegrande.vgmsgestionacademica.util.EntityStatus;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.vallegrande.vgmsgestionacademica.exception.ResourceNotFoundException;
import pe.edu.vallegrande.vgmsgestionacademica.model.Contact;
import pe.edu.vallegrande.vgmsgestionacademica.repository.ContactRepository;
import pe.edu.vallegrande.vgmsgestionacademica.service.ContactService;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
public class ContactServiceImpl implements ContactService {

    private final ContactRepository repository;

    @Override
    public Contact send(Contact contact) {
        contact.setSentAt(LocalDateTime.now());
        contact.setStatus(EntityStatus.PENDING);
        return repository.save(contact);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Contact> findAll() {
        return repository.findAllByOrderBySentAtDesc();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Contact> findByStatus(String status) {
        return repository.findByStatusOrderBySentAtDesc(status);
    }

    @Override
    public Contact markAsRead(Long id) {
        return repository.findById(id).map(c -> {
            c.setStatus(EntityStatus.READ);
            return repository.save(c);
        }).orElseThrow(() -> new ResourceNotFoundException("Contacto no encontrado: " + id));
    }
}

