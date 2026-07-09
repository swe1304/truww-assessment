import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;
import com.google.api.client.http.HttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.services.sheets.v4.Sheets;
import com.google.api.services.sheets.v4.SheetsScopes;
import com.google.api.services.sheets.v4.model.ValueRange;
import com.google.auth.http.HttpCredentialsAdapter;
import com.google.auth.oauth2.GoogleCredentials;

import java.io.FileInputStream;
import java.io.IOException;
import java.security.GeneralSecurityException;
import java.util.Collections;
import java.util.List;

public class GoogleSheetsReader {

    private static final String APPLICATION_NAME = "Google Sheets Reader";

    public static void main(String[] args) throws GeneralSecurityException, IOException {
        String credentialsPath = requireEnvVariable("GOOGLE_APPLICATION_CREDENTIALS");
        String spreadsheetId = requireEnvVariable("SPREADSHEET_ID");
        String sheetRange = System.getenv().getOrDefault("SHEET_RANGE", "Class Data");

        Sheets sheetsClient = createSheetsClient(credentialsPath);

        ValueRange response = sheetsClient.spreadsheets().values()
                .get(spreadsheetId, sheetRange)
                .execute();

        List<List<Object>> rows = response.getValues();

        if (rows == null || rows.isEmpty()) {
            System.out.println("No data found.");
            return;
        }

        printRows(rows);
    }

    private static Sheets createSheetsClient(String credentialsPath)
            throws GeneralSecurityException, IOException {
        HttpTransport httpTransport = GoogleNetHttpTransport.newTrustedTransport();

        GoogleCredentials credentials = GoogleCredentials
                .fromStream(new FileInputStream(credentialsPath))
                .createScoped(Collections.singletonList(SheetsScopes.SPREADSHEETS_READONLY));

        return new Sheets.Builder(httpTransport, GsonFactory.getDefaultInstance(),
                new HttpCredentialsAdapter(credentials))
                .setApplicationName(APPLICATION_NAME)
                .build();
    }

    private static void printRows(List<List<Object>> rows) {
        for (List<Object> row : rows) {
            System.out.println(row);
        }
    }

    private static String requireEnvVariable(String name) {
        String value = System.getenv(name);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Missing required environment variable: " + name);
        }
        return value;
    }
}
