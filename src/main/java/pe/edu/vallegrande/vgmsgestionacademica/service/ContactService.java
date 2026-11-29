package pe.edu.vallegrande.vgmsgestionacademica.service;

import pe.edu.vallegrande.vgmsgestionacademica.model.Contact;

import java.util.List;

/**
 * Contact-message lifecycle operations.
 * Manages messages submitted from the landing page; supports status transitions
 * from PENDING to READ.
 */public interface ContactService {
    Contact send(Contact contact);
    List<Contact> findAll();
    List<Contact> findByStatus(String status);
    Contact markAsRead(Long id);
}

