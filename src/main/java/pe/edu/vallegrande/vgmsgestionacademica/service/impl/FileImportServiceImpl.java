package pe.edu.vallegrande.vgmsgestionacademica.service.impl;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import pe.edu.vallegrande.vgmsgestionacademica.exception.FileProcessingException;
import pe.edu.vallegrande.vgmsgestionacademica.service.FileImportService;

import java.util.List;

@Service
public class FileImportServiceImpl implements FileImportService {

    @Override
    public <T> List<T> parse(MultipartFile file, ExcelParser<T> xlsxParser, CsvParser<T> csvParser) {
        String name = file.getOriginalFilename() != null
                ? file.getOriginalFilename().toLowerCase() : "(no filename)";
        try {
            if (name.endsWith(".xlsx")) return xlsxParser.parse(file);
            if (name.endsWith(".csv"))  return csvParser.parse(file);
            throw new IllegalArgumentException(
                    "Unsupported file format '" + name + "'. Only .xlsx and .csv are accepted.");
        } catch (IllegalArgumentException e) {
            throw e;
        } catch (java.io.IOException e) {
            throw new FileProcessingException(
                    "Failed to read file '" + name + "': " + e.getMessage(), e);
        }
    }
}
