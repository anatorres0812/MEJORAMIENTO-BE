package pe.edu.vallegrande.vgmsgestionacademica.rest;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import pe.edu.vallegrande.vgmsgestionacademica.model.Contact;
import pe.edu.vallegrande.vgmsgestionacademica.service.ContactService;

import java.util.List;

@RestController
@RequestMapping("/api/contacto")
@RequiredArgsConstructor
@Tag(name = "Contacto", description = "Mensajes de contacto desde la landing page")
public class ContactRest {

    private final ContactService service;

    @PostMapping
    @Operation(summary = "Enviar mensaje de contacto desde la landing")
    public ResponseEntity<Contact> send(@Valid @RequestBody Contact contact) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.send(contact));
    }

    @GetMapping
    @Operation(summary = "Listar todos los mensajes de contacto")
    public ResponseEntity<List<Contact>> findAll() {
        return ResponseEntity.ok(service.findAll());
    }

    @GetMapping("/estado/{estado}")
    @Operation(summary = "Listar mensajes por estado (PENDIENTE, LEIDO, RESPONDIDO)")
    public ResponseEntity<List<Contact>> findByStatus(@PathVariable("estado") String status) {
        return ResponseEntity.ok(service.findByStatus(status));
    }

    @PatchMapping("/{id}/leido")
    @Operation(summary = "Marcar mensaje como leido")
    public ResponseEntity<Contact> markAsRead(@PathVariable Long id) {
        return ResponseEntity.ok(service.markAsRead(id));
    }
}

