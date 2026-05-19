package com.example.sira;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.MenuInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.FileProvider;
import androidx.recyclerview.widget.RecyclerView;

import java.io.File;
import java.io.FileOutputStream;
import java.util.List;

public class ReportAdapter
        extends RecyclerView.Adapter<ReportAdapter.ViewHolder> {

    private Context context;

    private List<String> targets;

    public ReportAdapter(
            Context context,
            List<String> targets
    ) {

        this.context = context;
        this.targets = targets;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType
    ) {

        View view =
                LayoutInflater.from(context)
                        .inflate(
                                R.layout.item_report,
                                parent,
                                false
                        );

        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull ViewHolder holder,
            int position
    ) {

        String target =
                targets.get(position);

        holder.txtTarget.setText(
                "Target: " + target
        );

        holder.itemView.setOnClickListener(v -> {

            Intent intent =
                    new Intent(
                            context,
                            ReportDetailActivity.class
                    );

            intent.putExtra(
                    "TARGET_NUMBER",
                    target
            );

            context.startActivity(intent);
        });

        holder.btnMenu.setOnClickListener(v -> {

            PopupMenu popupMenu =
                    new PopupMenu(
                            context,
                            holder.btnMenu
                    );

            MenuInflater inflater =
                    popupMenu.getMenuInflater();

            inflater.inflate(
                    R.menu.report_menu,
                    popupMenu.getMenu()
            );

            popupMenu.setOnMenuItemClickListener(item -> {

                if (item.getItemId()
                        == R.id.menu_send_report) {

                    sendCyberCrimeEmail(target);

                    return true;
                }

                return false;
            });

            popupMenu.show();
        });
    }

    @Override
    public int getItemCount() {
        return targets.size();
    }

    private void sendCyberCrimeEmail(String target) {

        try {

            SharedPreferences pref =
                    context.getSharedPreferences(
                            "SIRA_REPORT_PREF",
                            Context.MODE_PRIVATE
                    );

            // =========================================
            // FULL FORENSIC REPORT TEXT (EMAIL BODY)
            // =========================================

            String report =
                    "S.I.R.A THREAT INTELLIGENCE DOSSIER\n\n"

                            + "TARGET NUMBER:\n"
                            + pref.getString("PDF_TARGET_NUMBER", "N/A")
                            + "\n\n"

                            + "REPORT ID:\n"
                            + pref.getString("PDF_REPORT_ID", "N/A")
                            + "\n\n"

                            + "INCIDENT DATE:\n"
                            + pref.getString("PDF_INCIDENT_DATE", "N/A")
                            + "\n\n"

                            + "TITLE:\n"
                            + pref.getString("PDF_TITLE", "N/A")
                            + "\n\n"

                            + "SCAM CLASSIFICATION:\n"
                            + pref.getString("PDF_CLASSIFICATION", "N/A")
                            + "\n\n"

                            + "THREAT INDICATORS:\n"
                            + pref.getString("PDF_THREAT_INDICATORS", "N/A")
                            + "\n\n"

                            + "EXTRACTED ARTIFACTS:\n"
                            + pref.getString("PDF_EXTRACTED_ARTIFACTS", "N/A")
                            + "\n\n"

                            + "EXECUTIVE SUMMARY:\n"
                            + pref.getString("PDF_EXECUTIVE_SUMMARY", "N/A")
                            + "\n\n"

                            + "EVIDENCE LOG:\n"
                            + pref.getString("PDF_EVIDENCE_LOG", "N/A")
                            + "\n\n"

                            + "CONVERSATION SUMMARY:\n"
                            + pref.getString("PDF_CONVERSATION_SUMMARY", "N/A")
                            + "\n\n"

                            + "ACTIONABLE INTELLIGENCE:\n"
                            + pref.getString("PDF_ACTIONABLE_INTELLIGENCE", "N/A");


            // =========================================
            // CREATE BASIC PDF
            // =========================================

            String fileName =
                    "SIRA_Report_" + System.currentTimeMillis() + ".pdf";

            File pdfFile = new File(
                    context.getExternalFilesDir("reports"),
                    fileName
            );

            if (pdfFile.getParentFile() != null &&
                    !pdfFile.getParentFile().exists()) {

                pdfFile.getParentFile().mkdirs();
            }

            android.graphics.pdf.PdfDocument pdfDocument =
                    new android.graphics.pdf.PdfDocument();

            android.graphics.Paint titlePaint =
                    new android.graphics.Paint();

            android.graphics.Paint textPaint =
                    new android.graphics.Paint();

            titlePaint.setTextSize(32);
            titlePaint.setFakeBoldText(true);

            textPaint.setTextSize(22);

            android.graphics.pdf.PdfDocument.PageInfo pageInfo =
                    new android.graphics.pdf.PdfDocument.PageInfo.Builder(
                            1200,
                            1800,
                            1
                    ).create();

            android.graphics.pdf.PdfDocument.Page page =
                    pdfDocument.startPage(pageInfo);

            android.graphics.Canvas canvas =
                    page.getCanvas();

            int x = 60;
            int y = 100;

            // =========================================
            // PDF CONTENT
            // =========================================

            canvas.drawText(
                    "S.I.R.A CYBER CRIME REPORT",
                    x,
                    y,
                    titlePaint
            );

            y += 100;

            canvas.drawText(
                    "Target Number: "
                            + pref.getString("PDF_TARGET_NUMBER", "N/A"),
                    x,
                    y,
                    textPaint
            );

            y += 70;

            canvas.drawText(
                    "Report ID: "
                            + pref.getString("PDF_REPORT_ID", "N/A"),
                    x,
                    y,
                    textPaint
            );

            y += 70;

            canvas.drawText(
                    "Scam Type: "
                            + pref.getString("PDF_CLASSIFICATION", "N/A"),
                    x,
                    y,
                    textPaint
            );

            y += 70;

            canvas.drawText(
                    "Incident Date: "
                            + pref.getString("PDF_INCIDENT_DATE", "N/A"),
                    x,
                    y,
                    textPaint
            );

            y += 70;

            canvas.drawText(
                    "Detection Status: CONFIRMED SCAM",
                    x,
                    y,
                    textPaint
            );

            y += 120;

            canvas.drawText(
                    "Generated By S.I.R.A",
                    x,
                    y,
                    textPaint
            );

            // =========================================
            // FINISH PDF
            // =========================================

            pdfDocument.finishPage(page);

            FileOutputStream fos =
                    new FileOutputStream(pdfFile);

            pdfDocument.writeTo(fos);

            fos.flush();

            fos.close();

            pdfDocument.close();

            // =========================================
            // PDF URI
            // =========================================

            Uri pdfUri = FileProvider.getUriForFile(
                    context,
                    context.getPackageName() + ".provider",
                    pdfFile
            );

            // =========================================
            // EMAIL INTENT
            // =========================================

            Intent emailIntent =
                    new Intent(Intent.ACTION_SEND);

            emailIntent.setPackage("com.google.android.gm");

            emailIntent.setType("application/pdf");

            emailIntent.putExtra(
                    Intent.EXTRA_EMAIL,
                    new String[]{"cybercrime.gov.in@gmail.com"}
            );

            emailIntent.putExtra(
                    Intent.EXTRA_SUBJECT,
                    "SIRA Cyber Crime Forensic Report"
            );

            // FULL FORENSIC REPORT IN EMAIL BODY
            emailIntent.putExtra(
                    Intent.EXTRA_TEXT,
                    report
            );

            // PDF ATTACHMENT
            emailIntent.putExtra(
                    Intent.EXTRA_STREAM,
                    pdfUri
            );

            emailIntent.addFlags(
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
            );

            context.startActivity(emailIntent);

        } catch (Exception e) {

            e.printStackTrace();

            android.widget.Toast.makeText(
                    context,
                    "Error: " + e.getMessage(),
                    android.widget.Toast.LENGTH_LONG
            ).show();
        }
    }
    public static class ViewHolder
            extends RecyclerView.ViewHolder {

        TextView txtTarget;

        ImageView btnMenu;

        public ViewHolder(
                @NonNull View itemView
        ) {

            super(itemView);

            txtTarget =
                    itemView.findViewById(
                            R.id.txt_report_target
                    );

            btnMenu =
                    itemView.findViewById(
                            R.id.btn_menu
                    );
        }
    }
}