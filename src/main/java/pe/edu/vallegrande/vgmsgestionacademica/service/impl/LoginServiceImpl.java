package pe.edu.vallegrande.vgmsgestionacademica.service.impl;
import pe.edu.vallegrande.vgmsgestionacademica.util.EntityStatus;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.vallegrande.vgmsgestionacademica.model.Administrator;
import pe.edu.vallegrande.vgmsgestionacademica.model.Student;
import pe.edu.vallegrande.vgmsgestionacademica.model.Teacher;
import pe.edu.vallegrande.vgmsgestionacademica.repository.AdministratorRepository;
import pe.edu.vallegrande.vgmsgestionacademica.repository.StudentRepository;
import pe.edu.vallegrande.vgmsgestionacademica.repository.TeacherRepository;
import pe.edu.vallegrande.vgmsgestionacademica.exception.InvalidCredentialsException;
import pe.edu.vallegrande.vgmsgestionacademica.service.LoginService;

import java.text.Normalizer;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class LoginServiceImpl implements LoginService {

    private static final String DNI_FORMAT = "\\d{8}";
    private static final boolean ACCOUNT_ACTIVE = true;

    private final StudentRepository    studentRepository;
    private final TeacherRepository      teacherRepository;
    private final AdministratorRepository administratorRepository;

    @Override
    public Map<String, Object> login(String username, String password,
                                     String role, String educationLevel) {
        if (username == null || password == null || role == null)
            throw new IllegalArgumentException(
                    "Missing credentials: username=" + (username == null ? "null" : "provided")
                    + ", password=" + (password == null ? "null" : "provided")
                    + ", role=" + (role == null ? "null" : "provided") + ".");

        return switch (role.trim().toUpperCase()) {
            case EntityStatus.ROLE_STUDENT     -> loginStudent(username.trim(), password.trim(), educationLevel);
            case EntityStatus.ROLE_TEACHER       -> loginTeacher(username.trim(), password.trim());
            case EntityStatus.ROLE_ADMIN  -> loginAdministrator(username.trim(), password.trim());
            default -> throw new InvalidCredentialsException(
                    "Unknown role '" + role.trim() + "'. Expected: "
                    + EntityStatus.ROLE_STUDENT + ", " + EntityStatus.ROLE_TEACHER
                    + ", or " + EntityStatus.ROLE_ADMIN + ".");
        };
    }

    private Map<String, Object> loginStudent(String username, String documentNumber, String educationLevel) {
        // Students identify with first name (or full name) as username and DNI as password.
        // This matches the academic deployment where students do not manage their own credentials;
        // the institution assigns DNI-based access and enforces it at enrollment time.
        if (!documentNumber.matches(DNI_FORMAT) || educationLevel == null || educationLevel.isBlank())
            throw new IllegalArgumentException(
                    "Student login requires an 8-digit DNI and a non-blank educationLevel. "
                    + "Received: documentNumber='" + documentNumber + "', educationLevel='" + educationLevel + "'.");

        Student student = studentRepository.findByDocumentNumber(documentNumber)
                .filter(est -> EntityStatus.ACTIVE.equals(est.getStatus()))
                .filter(est -> {
                    String name  = normalize(est.getFirstName());
                    String full = normalize(est.getFirstName() + " " + est.getLastName());
                    String input = normalize(username);
                    return input.equals(name) || input.equals(full);
                })
                .orElseThrow(() -> new InvalidCredentialsException("Nombre, DNI incorrecto o cuenta inactiva."));

        return buildResponse(new UserInfo(student.getId(),
                student.getFirstName() + " " + student.getLastName(),
                student.getFirstName(), student.getLastName(), "", EntityStatus.ROLE_STUDENT));
    }

    private Map<String, Object> loginTeacher(String email, String documentNumber) {
        // Teachers use their institutional email as username and their DNI as password.
        // The email is set at registration and the DNI never changes, so the credential
        // pair is stable without requiring a separate password management flow.
        Teacher teacher = teacherRepository.findByEmail(email)
                .filter(prof -> prof.getDocumentNumber() != null && prof.getDocumentNumber().equals(documentNumber))
                .filter(prof -> EntityStatus.ACTIVE.equals(prof.getStatus()))
                .orElseThrow(() -> new InvalidCredentialsException("Correo, DNI incorrecto o cuenta inactiva."));

        return buildResponse(new UserInfo(teacher.getId(), teacher.getEmail(),
                teacher.getFirstName(), teacher.getLastName(), teacher.getEmail(), EntityStatus.ROLE_TEACHER));
    }

    private Map<String, Object> loginAdministrator(String username, String password) {
        Administrator administrator = administratorRepository.findAll().stream()
                .filter(adm -> adm.getPassword() != null && adm.getPassword().equals(password))
                .filter(adm -> username.equalsIgnoreCase("admin")
                        || (adm.getEmail() != null && adm.getEmail().equalsIgnoreCase(username)))
                .findFirst()
                .orElseThrow(() -> new InvalidCredentialsException("Usuario o contraseña incorrectos."));

        return buildResponse(new UserInfo(administrator.getId(), username,
                administrator.getName(), "", administrator.getEmail(), EntityStatus.ROLE_ADMIN));
    }

    private record UserInfo(Long id, String username, String firstName,
                            String lastName, String email, String role) {}

    private Map<String, Object> buildResponse(UserInfo u) {
        Map<String, Object> resp = new HashMap<>();
        resp.put("id",        u.id());
        resp.put("username",  u.username());
        resp.put("firstName", u.firstName());
        resp.put("lastName",  u.lastName());
        resp.put("email",     u.email());
        resp.put("role",      u.role());
        resp.put("active",    ACCOUNT_ACTIVE);
        resp.put("token",     UUID.randomUUID().toString());
        return resp;
    }

    private String normalize(String input) {
        if (input == null) return "";
        return Normalizer.normalize(input.trim().replaceAll("\\s+", " "), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "").toLowerCase();
    }
}
