package pe.edu.vallegrande.vgmsgestionacademica.dto.student;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StudentRequestDto {

    @JsonProperty("studentCode")
    private String studentCode;

    @JsonProperty("documentType")
    private String documentType;

    @JsonProperty("documentNumber")
    private String documentNumber;

    @JsonProperty("firstName")
    private String firstName;

    @JsonProperty("lastName")
    private String lastName;

    @JsonProperty("birthDate")
    private String birthDate;

    @JsonProperty("gender")
    private String gender;

    // Datos del apoderado
    @JsonProperty("guardianDocumentType")
    private String guardianDocumentType;

    @JsonProperty("guardianDocumentNumber")
    private String guardianDocumentNumber;

    @JsonProperty("guardianFirstName")
    private String guardianFirstName;

    @JsonProperty("guardianLastName")
    private String guardianLastName;

    @JsonProperty("guardianPhone")
    private String guardianPhone;

    @JsonProperty("guardianEmail")
    private String guardianEmail;

    @JsonProperty("guardianRelationship")
    private String guardianRelationship;

    // Asignación académica
    @JsonProperty("educationLevel")
    private String educationLevel;

    @JsonProperty("gradoId")
    private Long gradeId;

    @JsonProperty("seccionId")
    private Long sectionId;

    @JsonProperty("periodoId")
    private Long periodId;
}