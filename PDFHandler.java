import java.io.File;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.pdfbox.io.RandomAccessReadBufferedFile;
public class PDFHandler {
    public static String extracttextfrompdf(File pdffile) throws Exception {
        try (PDDocument document = Loader.loadPDF(new RandomAccessReadBufferedFile(pdffile))) {
            if (document.isEncrypted()) {
                throw new Exception("PDF is encrypted/password-protected. Please provide an unencrypted PDF.");
            }
            PDFTextStripper stripper = new PDFTextStripper();
            stripper.setSortByPosition(true);
            String text = stripper.getText(document);
            if (text == null || text.trim().isEmpty()) {
                throw new Exception("No readable text found in PDF. The file may contain only scanned images.");
            }
            return text;
        }
    }
}
