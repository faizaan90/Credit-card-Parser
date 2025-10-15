import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class CreditCardParser {

    public static void main(String[] args) {
        // Folder where PDFs are located
        String folderPath = ".";

        // PDF filenames
        String[] pdfFiles = {
                "HDFC_Bank_Statement.pdf",
                "ICICI_Bank_Statement.pdf",
                "Axis_Bank_Statement.pdf",
                "Kotak_Mahindra_Bank_Statement.pdf",
                "SBI_Bank_Statement.pdf"
        };

        String csvFile = "output.csv";

        try (BufferedWriter writer = Files.newBufferedWriter(Paths.get(csvFile))) {
            // CSV headers
            writer.write("Bank,Date,Description,Amount,Type\n");

            for (String pdfFile : pdfFiles) {
                System.out.println("Parsing " + pdfFile + "...");
                String bankName = pdfFile.split("_Bank_Statement")[0];

                PDDocument document = PDDocument.load(new File(folderPath + "/" + pdfFile));
                PDFTextStripper pdfStripper = new PDFTextStripper();
                String text = pdfStripper.getText(document);
                document.close();

                String[] lines = text.split("\\r?\\n");

                for (String line : lines) {
                    line = line.trim();
                    if (line.isEmpty()) continue;

                    String date = "";
                    String description = "";
                    String amount = "";
                    String type = "";

                    // Regex patterns to extract dates and amounts (common formats)
                    Pattern datePattern = Pattern.compile("\\d{1,2}[-/]\\d{1,2}[-/]\\d{2,4}");
                    Pattern amountPattern = Pattern.compile("[0-9,.]+");

                    Matcher dateMatcher = datePattern.matcher(line);
                    Matcher amountMatcher = amountPattern.matcher(line);

                    // Detect debit/credit keywords
                    if (line.toLowerCase().contains("debit") || line.toLowerCase().contains("withdrawal")) {
                        type = "Debit";
                    } else if (line.toLowerCase().contains("credit") || line.toLowerCase().contains("deposit")) {
                        type = "Credit";
                    } else {
                        continue; // skip lines without transactions
                    }

                    if (dateMatcher.find()) {
                        date = dateMatcher.group();
                    }

                    if (amountMatcher.find()) {
                        amount = amountMatcher.group().replaceAll(",", ""); // remove commas
                    }

                    // Remove date and amount from line to get description
                    description = line.replace(date, "").replace(amount, "").replaceAll("(?i)debit|credit|withdrawal|deposit", "").trim();

                    // Write to CSV
                    writer.write(bankName + "," + date + "," + description + "," + amount + "," + type + "\n");
                }
            }

            System.out.println("Extraction complete! Check " + csvFile);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
