package pe.edu.vallegrande.vgmsgestionacademica.util;

import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.function.Consumer;

/**
 * Shared infrastructure for Excel generation from a classpath template.
 * Centralises template loading, workbook lifecycle and error wrapping so
 * individual generators only need to supply the sheet-population logic.
 */
public final class ExcelTemplateLoader {

    private ExcelTemplateLoader() {}

    /**
     * Opens the given classpath template, passes its first sheet to
     * {@code populateSheet}, writes the workbook and returns the bytes.
     *
     * @param callerClass   class whose classloader resolves the template path
     * @param templatePath  classpath-relative path, e.g. {@code /plantillas/Foo.xlsx}
     * @param sheetName     preferred sheet name; falls back to sheet 0 if not found
     * @param populateSheet callback that writes data into the sheet
     * @throws IOException if the template is missing or the workbook cannot be written
     */
    public static byte[] generate(
            Class<?> callerClass,
            String templatePath,
            String sheetName,
            WorkbookConsumer populateSheet) throws IOException {

        try (InputStream input = callerClass.getResourceAsStream(templatePath)) {

            if (input == null) {
                throw new IOException("No se encontró la plantilla: " + templatePath);
            }

            try (Workbook workbook = WorkbookFactory.create(input);
                 ByteArrayOutputStream output = new ByteArrayOutputStream()) {

                Sheet sheet = workbook.getSheet(sheetName);
                if (sheet == null) sheet = workbook.getSheetAt(0);

                populateSheet.accept(workbook, sheet);

                workbook.write(output);
                return output.toByteArray();

            } catch (IOException ex) {
                throw ex;
            } catch (Exception ex) {
                throw new IOException("Error generando Excel desde plantilla '"
                        + templatePath + "': " + ex.getMessage(), ex);
            }
        }
    }

    /**
     * Callback supplied by each generator; receives the open workbook and
     * the target sheet.
     */
    @FunctionalInterface
    public interface WorkbookConsumer {
        void accept(Workbook workbook, Sheet sheet) throws IOException;
    }
}
