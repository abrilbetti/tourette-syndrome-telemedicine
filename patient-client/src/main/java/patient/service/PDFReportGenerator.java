package patient.service;

import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import patient.model.MonitoringSession;
import patient.model.Patient;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;


import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.util.List;

/**
 * This class is in charge of generating the PDF files of the monitoring session the user has selected.
 * This class, for this purpose, uses the Apache PDFBox library.
 */
public class PDFReportGenerator {
    private static final Color PRIMARY_BLUE = new Color(11, 60, 93);   // Deep navy
    private static final Color ACCENT_BLUE = new Color(29, 138, 201);  // Bright teal-blue



    /**
     * Method that generates a PDF file containing the patient's data and the selected monitoring sessions.
     * @param patient the logged-in patient.
     * @param sessionsToBeExportedAsPDF list of the monitoring sessions selected by the user to export.
     * @param outputFile the file path where the generated PDF file will be saved.
     * @throws IOException if any error occurs while writing content or saving the file.
     */
    public static void generateReportsPDF(Patient patient, List<MonitoringSession> sessionsToBeExportedAsPDF, File outputFile) throws IOException {
        // We create a new PDF Document container that is closed using try-with-resources to prevent memory leaks
        try(PDDocument document = new PDDocument()) {
            // We crate a blank page and add it to the document
            PDPage page = new PDPage();
            document.addPage(page);

            PDRectangle logoBox = page.getMediaBox();
            float pageWidth = logoBox.getWidth();


            // Now, we open a ContentStream to write elements in the created page
            try(PDPageContentStream contentStream = new PDPageContentStream(document, page)) {
                //LOGO
                setLogo(contentStream, document, pageWidth);

                // HEADER
                setHeader(contentStream);

                // PATIENT'S DATA
                setPatientData(contentStream, patient, pageWidth);

                // SESSIONS DATA
                setSessionsData(contentStream, sessionsToBeExportedAsPDF, pageWidth);
            }
            // Save the document to the user's chosen file destination
            document.save(outputFile);
        }
    }

    /**
     * Method in charge of setting the logo in the PDF document
     * @param contentStream ContentStream instance to write elements
     * @param document PDF document container created and where we want to place things
     * @param pageWidth width of the created logo box
     * @throws IOException is any of the used ContentStream's methods fail
     */
    private static void setLogo(PDPageContentStream contentStream, PDDocument document, float pageWidth) throws IOException {
        // LOGO
        try {
            URL logoUrl = PDFReportGenerator.class.getResource("/TicTrack_Logo.png");
            //File logoFile = new File(logoPath);

            if (logoUrl != null) {
                // We read the bytes directly from the URL stream
                byte[] imageBytes = logoUrl.openStream().readAllBytes();
                PDImageXObject logoImage = PDImageXObject.createFromByteArray(document, imageBytes, "TicTrack_Logo");

                // Define desired logo dimensions on the PDF page
                float logoWidth = 220;
                float logoHeight = 190;
                // Calculate X coordinate to center the logo horizontally: (PageWidth - LogoWidth) / 2
                float logoX = (pageWidth - logoWidth) / 2;
                float logoY = 580; // Near the top edge

                contentStream.drawImage(logoImage, logoX, logoY, logoWidth, logoHeight);
            } else{
                // We print an error message if the logo was not found in the specified resource
                System.err.println("Logo resource not found in classpath: /TicTrack_Logo.png");
            }
        } catch (Exception e) {
            // Fallback or skip if logo file is missing during mock testing
            System.err.println("Logo image could not be loaded: " + e.getMessage());
        }
    }

    /**
     * Method in charge of setting the header of the generated PDF file.
     * @param contentStream ContentStream instance to write elements.
     * @throws IOException if any of the contentStream used methods fail.
     */
    private static void setHeader(PDPageContentStream contentStream) throws IOException {
        /*
                We include beginText() and endText() blocks because, in PDFBox, text must always be wrapped with these blocks.
        */
        contentStream.beginText();

        contentStream.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 18);
        contentStream.setNonStrokingColor(PRIMARY_BLUE); // App color applied

        // Center-align the text
        // x=50 (left margin), y=750 (near the top of the page)
        contentStream.newLineAtOffset(50, 550);
        contentStream.showText("TicTrack - Patient Medical Reports");
        contentStream.endText();
    }

    /**
     * Method in charge of including the patient's personal data in the PDF file
     * @param contentStream object of contentStream to write elements.
     * @throws IOException if any of the contentStream used methods fail.
     */
    private static void setPatientData(PDPageContentStream contentStream, Patient patient, float pageWidth) throws IOException {
        // Section header and divider line
        contentStream.beginText();
        contentStream.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 12);
        contentStream.setNonStrokingColor(PRIMARY_BLUE);
        contentStream.newLineAtOffset(50, 510);
        contentStream.showText("Patient's Data");
        contentStream.endText();

        contentStream.setStrokingColor(PRIMARY_BLUE);
        contentStream.setLineWidth(1f);
        contentStream.moveTo(50, 500); // starting point of the separator line
        contentStream.lineTo(pageWidth - 50, 500); // end point of the line
        contentStream.stroke();

        // Patient data
        contentStream.beginText();
        contentStream.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 11);
        contentStream.newLineAtOffset(50, 480);
        contentStream.showText("Patient Name: " + patient.getName() + " " + patient.getSurname());

        contentStream.newLineAtOffset(0, -15);
        contentStream.showText("Email: " + patient.getEmail() + " | Phone: " + patient.getPhoneNumber());
        contentStream.endText();
    }

    /**
     * Method in charge of looping through and including the selected monitoring sessions in the PDF file.
     *
     * @param contentStream object of contentStream to write elements.
     * @param sessions list of the monitoring sessions selected by the user.
     * @throws IOException if any of the contentStream used methods fail.
     */
    private static void setSessionsData(PDPageContentStream contentStream, List<MonitoringSession> sessions, float pageWidth) throws IOException {
        // First, we check the list of sessions is not empty
        if (sessions == null || sessions.isEmpty()) {
            contentStream.beginText();
            contentStream.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_OBLIQUE), 10);
            contentStream.newLineAtOffset(50, 420);
            contentStream.showText("No monitoring sessions selected for export.");
            contentStream.endText();
            return;
        }

        // Starting vertical tracking coordinate for the first session row
        float yPosition = 420;
        int sessionCounter = 1;

        for (MonitoringSession session : sessions) {
            // Page boundary check on the vertical axis
            if (yPosition < 100) {
                // Break or add new page logic if necessary for long lists
                break;
            }

            // Session section header and line divider
            contentStream.beginText();
            contentStream.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 12);
            contentStream.setNonStrokingColor(PRIMARY_BLUE);
            contentStream.newLineAtOffset(50, yPosition);
            contentStream.showText("Session " + sessionCounter);
            contentStream.endText();

            contentStream.setStrokingColor(PRIMARY_BLUE);
            contentStream.setLineWidth(0.75f);
            contentStream.moveTo(50, yPosition - 7);
            contentStream.lineTo(pageWidth - 50, yPosition - 7);
            contentStream.stroke();

            // Session details
            contentStream.beginText();
            contentStream.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 10);
            contentStream.setStrokingColor(ACCENT_BLUE);

            contentStream.newLineAtOffset(50, yPosition-25);
            contentStream.showText("Session ID: " + session.getMonitoringSessionID() +
                    " | Date: " + session.getStartTime().toLocalDate() +
                    " | Time: " + session.getStartTime().getHour() + ":" + session.getStartTime().getMinute() + " - " + session.getEndTime().getHour() + ":" + session.getEndTime().getMinute());

            contentStream.newLineAtOffset(0, -14);
            contentStream.showText("State: " + session.getMonitoringState() +
                    " | Signals Measured: " + session.getSignalMeasured());
            contentStream.endText();

            // todo check if the signalMeasured is included in the PDF file or not

            // Drop down further for the next session entry block --> separates the monitoring sessions in the vertical axis
            yPosition -= 65;
            sessionCounter++;
        }
    }

}
