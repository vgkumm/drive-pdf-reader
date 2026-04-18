import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.services.drive.Drive;
import com.google.api.services.drive.DriveScopes;
import com.google.auth.http.HttpCredentialsAdapter;
import com.google.auth.oauth2.GoogleCredentials;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;

public class DriveReader {
    public static void main(String[] args) throws Exception {
        if (args.length < 2) {
            System.err.println("Usage: java -jar drive-reader.jar <credentials.json> <fileId1,fileId2,...> [output-name]");
            System.err.println("  output-name: base name for saving files (e.g. 'report' saves report_1.pdf, report_1.txt, ...)");
            System.exit(1);
        }

        String credentialsPath = args[0];
        String[] fileIds = args[1].split(",");
        String outputBase = args.length >= 3 ? args[2] : null;

        GoogleCredentials credentials = GoogleCredentials
            .fromStream(new FileInputStream(credentialsPath))
            .createScoped(List.of(DriveScopes.DRIVE_READONLY));

        Drive drive = new Drive.Builder(
            GoogleNetHttpTransport.newTrustedTransport(),
            GsonFactory.getDefaultInstance(),
            new HttpCredentialsAdapter(credentials))
            .setApplicationName("PDF Reader")
            .build();

        for (int i = 0; i < fileIds.length; i++) {
            String fileId = fileIds[i].trim();
            String suffix = fileIds.length > 1 ? "_" + (i + 1) : "";

            InputStream pdfStream = drive.files().get(fileId).executeMediaAsInputStream();
            byte[] pdfBytes = pdfStream.readAllBytes();

            if (outputBase != null) {
                String pdfPath = outputBase + suffix + ".pdf";
                Files.write(Paths.get(pdfPath), pdfBytes);
                System.err.println("PDF saved: " + pdfPath);
            }

            PDDocument doc = Loader.loadPDF(pdfBytes);
            String text = new PDFTextStripper().getText(doc);
            doc.close();

            if (outputBase != null) {
                String txtPath = outputBase + suffix + ".txt";
                try (FileOutputStream fos = new FileOutputStream(txtPath)) {
                    fos.write(text.getBytes());
                }
                System.err.println("Text saved: " + txtPath);
            } else {
                System.out.println("=== File " + fileId + " ===");
                System.out.println(text);
            }
        }
    }
}
