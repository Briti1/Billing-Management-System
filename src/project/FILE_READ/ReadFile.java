/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package project.FILE_READ;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.swing.JFileChooser;
import javax.swing.filechooser.FileNameExtensionFilter;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
/**
 *
 * @author KIIT
 */



public class ReadFile {

    // Method to read text from a selected PDF file
    public static String readFromPDF() {
        StringBuilder text = new StringBuilder();
        
        // Open file chooser for the user to select a PDF file
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Select a PDF file");
        fileChooser.setAcceptAllFileFilterUsed(false);
        fileChooser.addChoosableFileFilter(new FileNameExtensionFilter("PDF Documents", "pdf"));

        // Show file chooser and get the result
        int result = fileChooser.showOpenDialog(null);
        
        // If the user selects a file
        if (result == JFileChooser.APPROVE_OPTION) {
            File selectedFile = fileChooser.getSelectedFile();
            try {
                // Validate if it's a PDF file
                if (!selectedFile.exists() || !selectedFile.getName().endsWith(".pdf")) {
                    System.out.println("Selected file is not a valid PDF.");
                    return "";
                }

                // Load the selected PDF file
                InputStream pdfInputStream = new FileInputStream(selectedFile);
                PDDocument document = PDDocument.load(pdfInputStream);
                
                // Use PDFTextStripper to extract text
                PDFTextStripper pdfStripper = new PDFTextStripper();
                text.append(pdfStripper.getText(document));
                document.close();
                
                // Parse the extracted text
                parseAndStoreData(text.toString());

            } catch (IOException e) {
                System.out.println("Error loading PDF: " + e.getMessage());
                e.printStackTrace();
            }
        } else {
            // User canceled the file selection
            System.out.println("No file selected.");
        }

        return text.toString();
    }

    // Method to parse extracted text and store product data
    private static void parseAndStoreData(String extractedText) {
        // Parse the extracted text to get relevant fields for your 'product' table
        String productId = extractProductId(extractedText);
        String productName = extractProductName(extractedText);
        double rate = extractRate(extractedText);
        String description = extractDescription(extractedText);
        String activate = "YES"; // Assuming product is always active (can be changed as needed)
        int quantity = extractQuantity(extractedText);
        String mfgDate = extractMfgDate(extractedText);  // Modified to handle date format
        String expDate = extractExpDate(extractedText);  // Modified to handle date format

        // Insert the extracted data into the 'product' table
        DatabaseHandler.insertProductData(productId, productName, rate, description, activate, quantity, mfgDate, expDate);
    }


// Extract Product ID from the text using a refined regex
private static String extractProductId(String text) {
    // Adjust regex to capture alphanumeric product IDs, ensuring it doesn't match company names
    String regex = "[A-Za-z0-9]{6,}";  // Assuming product IDs are alphanumeric and at least 6 characters
    return extractDataWithRegex(text, regex);
}


    // Extract Product Name
    private static String extractProductName(String text) {
        // Adjust regex to capture product names (simple example)
        String regex = "[A-Za-z ]+"; // Example for extracting product names like 'RING'
        return extractDataWithRegex(text, regex);
    }

    // Extract Rate (as double)
    private static double extractRate(String text) {
        String regex = "(\\d+\\.\\d{2})"; // Matches rates like 99.00, 100.50
        String rateStr = extractDataWithRegex(text, regex);
        if (rateStr.isEmpty()) {
            System.out.println("Warning: Rate not found. Setting to 0.0.");
            return 0.0;  // Default rate if not found
        }
        return Double.parseDouble(rateStr);  // Convert the extracted rate to a double
    }

    // Extract Description
    private static String extractDescription(String text) {
        String regex = "[A-Za-z ]+"; // Example for extracting description
        return extractDataWithRegex(text, regex);
    }

    // Extract Quantity
    private static int extractQuantity(String text) {
        String regex = "(\\d+)";  // Matches integers for quantity
        String quantityStr = extractDataWithRegex(text, regex);
        if (quantityStr.isEmpty()) {
            System.out.println("Warning: Quantity not found. Setting to 0.");
            return 0;  // Default quantity if not found
        }
        return Integer.parseInt(quantityStr);  // Convert the extracted quantity to an integer
    }

    // Extract Manufacturing Date and convert to YYYY-MM-DD format
    private static String extractMfgDate(String text) {
        // Modify regex to capture dates like '07-11-2024' (DD-MM-YYYY format)
        String regex = "(\\d{2}-\\d{2}-\\d{4})";
        String dateStr = extractDataWithRegex(text, regex);
        
        if (!dateStr.isEmpty()) {
            return convertDateFormat(dateStr, "dd-MM-yyyy", "yyyy-MM-dd");
        }
        return "";
    }

    // Extract Expiry Date and convert to YYYY-MM-DD format
    private static String extractExpDate(String text) {
        // Modify regex to capture dates like '07-11-2024' (DD-MM-YYYY format)
        String regex = "(\\d{2}-\\d{2}-\\d{4})";
        String dateStr = extractDataWithRegex(text, regex);
        
        if (!dateStr.isEmpty()) {
            return convertDateFormat(dateStr, "dd-MM-yyyy", "yyyy-MM-dd");
        }
        return "";
    }

    // Convert date from one format to another
    private static String convertDateFormat(String dateStr, String inputFormat, String outputFormat) {
        try {
            SimpleDateFormat inputSdf = new SimpleDateFormat(inputFormat, Locale.ENGLISH);
            SimpleDateFormat outputSdf = new SimpleDateFormat(outputFormat);
            Date date = inputSdf.parse(dateStr);
            return outputSdf.format(date);
        } catch (Exception e) {
            System.out.println("Error converting date: " + e.getMessage());
            return "";
        }
    }

    // Generic method to extract data using regular expressions
    private static String extractDataWithRegex(String text, String regex) {
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(text);
        if (matcher.find()) {
            return matcher.group(0).trim();
        }
        return "";
    }

    public static void main(String[] args) {
        // Call the method to read and extract text from selected PDF
        String extractedText = readFromPDF();
        if (!extractedText.isEmpty()) {
            System.out.println("Extracted Text from PDF: ");
            System.out.println(extractedText);
        } else {
            System.out.println("No text extracted from the PDF.");
        }
    }
}
