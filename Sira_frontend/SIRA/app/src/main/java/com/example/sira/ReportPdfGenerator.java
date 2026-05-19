package com.example.sira;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.pdf.PdfDocument;

import java.io.File;
import java.io.FileOutputStream;

public class ReportPdfGenerator {

    public static File generatePdf(
            Context context,
            String targetNumber,
            String reportId,
            String incidentDate,
            String briefingTitle,
            String scamClassification,
            String threatIndicators,
            String extractedArtifacts,
            String executiveSummary,
            String evidenceLog,
            String conversationSummary,
            String actionableIntelligence
    ) {

        try {

            // PDF FILE
            File pdfFile = new File(
                    context.getCacheDir(),
                    "SIRA_Report.pdf"
            );

            PdfDocument pdfDocument = new PdfDocument();

            PdfDocument.PageInfo pageInfo =
                    new PdfDocument.PageInfo.Builder(
                            1200,
                            3000,
                            1
                    ).create();

            PdfDocument.Page page =
                    pdfDocument.startPage(pageInfo);

            Canvas canvas = page.getCanvas();

            Paint titlePaint = new Paint();
            titlePaint.setTextSize(40);
            titlePaint.setTypeface(Typeface.DEFAULT_BOLD);

            Paint headingPaint = new Paint();
            headingPaint.setTextSize(24);
            headingPaint.setTypeface(Typeface.DEFAULT_BOLD);

            Paint textPaint = new Paint();
            textPaint.setTextSize(18);

            int x = 50;
            int y = 80;

            // HEADER
            canvas.drawText("S.I.R.A", x, y, titlePaint);

            y += 50;

            canvas.drawText(
                    "THREAT INTELLIGENCE DOSSIER",
                    x,
                    y,
                    textPaint
            );

            y += 60;

            canvas.drawLine(x, y, 1100, y, textPaint);

            y += 60;

            // TARGET
            canvas.drawText("TARGET IDENTIFIER:", x, y, headingPaint);

            y += 35;

            canvas.drawText(targetNumber, x, y, textPaint);

            y += 60;

            // REPORT ID
            canvas.drawText("REPORT ID:", x, y, headingPaint);

            y += 35;

            canvas.drawText(reportId, x, y, textPaint);

            y += 60;

            // INCIDENT DATE
            canvas.drawText("INCIDENT DATE:", x, y, headingPaint);

            y += 35;

            canvas.drawText(incidentDate, x, y, textPaint);

            y += 70;

            // TITLE
            Paint redPaint = new Paint();
            redPaint.setTextSize(30);
            redPaint.setTypeface(Typeface.DEFAULT_BOLD);

            canvas.drawText(
                    briefingTitle,
                    x,
                    y,
                    redPaint
            );

            y += 70;

            // SCAM CLASSIFICATION
            y = drawSection(
                    canvas,
                    "SCAM CLASSIFICATION:",
                    scamClassification,
                    x,
                    y,
                    headingPaint,
                    textPaint
            );

            // THREAT INDICATORS
            y = drawSection(
                    canvas,
                    "THREAT INDICATORS:",
                    threatIndicators,
                    x,
                    y,
                    headingPaint,
                    textPaint
            );

            // EXTRACTED ARTIFACTS
            y = drawSection(
                    canvas,
                    "EXTRACTED ARTIFACTS:",
                    extractedArtifacts,
                    x,
                    y,
                    headingPaint,
                    textPaint
            );

            // EXECUTIVE SUMMARY
            y = drawSection(
                    canvas,
                    "EXECUTIVE SUMMARY:",
                    executiveSummary,
                    x,
                    y,
                    headingPaint,
                    textPaint
            );

            // EVIDENCE LOG
            y = drawSection(
                    canvas,
                    "EVIDENCE LOG:",
                    evidenceLog,
                    x,
                    y,
                    headingPaint,
                    textPaint
            );

            // CONVERSATION SUMMARY
            y = drawSection(
                    canvas,
                    "AGENT ENGAGEMENT SUMMARY:",
                    conversationSummary,
                    x,
                    y,
                    headingPaint,
                    textPaint
            );

            // ACTIONABLE INTELLIGENCE
            y = drawSection(
                    canvas,
                    "ACTIONABLE INTELLIGENCE:",
                    actionableIntelligence,
                    x,
                    y,
                    headingPaint,
                    textPaint
            );

            pdfDocument.finishPage(page);

            FileOutputStream fos =
                    new FileOutputStream(pdfFile);

            pdfDocument.writeTo(fos);

            pdfDocument.close();

            fos.close();

            return pdfFile;

        } catch (Exception e) {

            e.printStackTrace();

            return null;
        }
    }

    private static int drawSection(
            Canvas canvas,
            String title,
            String content,
            int x,
            int y,
            Paint headingPaint,
            Paint textPaint
    ) {

        canvas.drawText(title, x, y, headingPaint);

        y += 35;

        String[] lines = content.split("\n");

        for (String line : lines) {

            canvas.drawText(line, x, y, textPaint);

            y += 28;
        }

        y += 40;

        return y;
    }
}