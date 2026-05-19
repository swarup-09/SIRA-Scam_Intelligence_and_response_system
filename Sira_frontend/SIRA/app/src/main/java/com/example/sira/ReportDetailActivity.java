package com.example.sira;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ReportDetailActivity extends AppCompatActivity {

    // PDF DATA VARIABLES
    public static String PDF_TARGET_NUMBER = "";
    public static String PDF_REPORT_ID = "";
    public static String PDF_INCIDENT_DATE = "";
    public static String PDF_BRIEFING_TITLE = "";
    public static String PDF_SCAM_CLASSIFICATION = "";
    public static String PDF_THREAT_INDICATORS = "";
    public static String PDF_EXTRACTED_ARTIFACTS = "";
    public static String PDF_EXECUTIVE_SUMMARY = "";
    public static String PDF_EVIDENCE_LOG = "";
    public static String PDF_CONVERSATION_SUMMARY = "";
    public static String PDF_ACTIONABLE_INTELLIGENCE = "";

    // UI
    private TextView txtTargetNumber, txtReportId, txtIncidentDate,
            txtBriefingTitle, txtScamClassification, txtThreatIndicators,
            txtExtractedArtifacts, txtExecutiveSummary,
            txtEvidenceLog, txtConversationSummary,
            txtActionableIntelligence, txtLoadingStatus;

    private ProgressBar progressLoading;

    private LinearLayout layoutReportContent;

    private String targetNumber;

    // REGEX
    private static final Pattern URL_PATTERN =
            Pattern.compile("https?://[\\w\\-._~:/?#\\[\\]@!$&'()*+,;=%]+",
                    Pattern.CASE_INSENSITIVE);

    private static final Pattern BARE_DOMAIN_PATTERN =
            Pattern.compile("\\b([a-zA-Z0-9\\-]+\\.(?:com|in|net|org|co\\.in|info|biz|xyz|online|site|app|io))\\b");

    private static final Pattern PHONE_PATTERN =
            Pattern.compile("(?:\\+91[\\s\\-]?)?[6-9]\\d{9}|\\+91[\\s\\-]?\\d{5}[\\-\\s]?\\d{5}");

    private static final Pattern UPI_PATTERN =
            Pattern.compile("[a-zA-Z0-9._%+\\-]+@[a-zA-Z]{2,}");

    private static final Set<String> LEGIT_EMAIL_DOMAINS =
            new java.util.HashSet<>(
                    java.util.Arrays.asList(
                            "gmail.com",
                            "yahoo.com",
                            "hotmail.com",
                            "outlook.com",
                            "rediffmail.com"
                    )
            );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_report_detail);

        targetNumber = getIntent().getStringExtra("TARGET_NUMBER");

        txtTargetNumber = findViewById(R.id.txt_target_number);
        txtReportId = findViewById(R.id.txt_report_id);
        txtIncidentDate = findViewById(R.id.txt_incident_date);
        txtBriefingTitle = findViewById(R.id.txt_briefing_title);
        txtScamClassification = findViewById(R.id.txt_scam_classification);
        txtThreatIndicators = findViewById(R.id.txt_threat_indicators);
        txtExtractedArtifacts = findViewById(R.id.txt_extracted_artifacts);
        txtExecutiveSummary = findViewById(R.id.txt_executive_summary);
        txtEvidenceLog = findViewById(R.id.txt_evidence_log);
        txtConversationSummary = findViewById(R.id.txt_conversation_summary);
        txtActionableIntelligence = findViewById(R.id.txt_actionable_intelligence);
        txtLoadingStatus = findViewById(R.id.txt_loading_status);
        progressLoading = findViewById(R.id.progress_loading);
        layoutReportContent = findViewById(R.id.layout_report_content);

        txtTargetNumber.setText(
                targetNumber != null ? targetNumber : "UNKNOWN"
        );

        new Handler(Looper.getMainLooper())
                .postDelayed(this::buildReportLocally, 1200);
    }

    private void buildReportLocally() {

        Gson gson = new Gson();

        SharedPreferences convPref =
                getSharedPreferences(
                        "agent_conversations",
                        Context.MODE_PRIVATE
                );

        String convJson =
                convPref.getString(targetNumber, "[]");

        Type chatType =
                new TypeToken<ArrayList<ChatMessage>>() {}.getType();

        List<ChatMessage> conversation =
                gson.fromJson(convJson, chatType);

        if (conversation == null) {
            conversation = new ArrayList<>();
        }

        SharedPreferences spamPref =
                getSharedPreferences(
                        "spam_tracker",
                        Context.MODE_PRIVATE
                );

        int spamCount =
                spamPref.getInt("spam_count", 0);

        String spamDate =
                spamPref.getString("date", "");

        String scamMsgJson =
                spamPref.getString("scam_messages", "[]");

        Type smsType =
                new TypeToken<ArrayList<SmsModel>>() {}.getType();

        List<SmsModel> scamMessages =
                gson.fromJson(scamMsgJson, smsType);

        if (scamMessages == null) {
            scamMessages = new ArrayList<>();
        }

        ExtractionOutput.ExtractedIntelligence nerIntel =
                SpamTracker.getExtractedIntelligence(
                        this,
                        targetNumber
                );

        StringBuilder fullCorpus = new StringBuilder();

        for (SmsModel sms : scamMessages) {
            fullCorpus.append(sms.getBody()).append(" ");
        }

        for (ChatMessage cm : conversation) {
            fullCorpus.append(cm.getText()).append(" ");
        }

        String corpus = fullCorpus.toString();

        Set<String> urls = extractUrls(corpus);

        Set<String> phones =
                extractPhones(corpus, targetNumber);

        Set<String> upiIds =
                extractUpi(corpus);

        if (nerIntel != null) {

            if (nerIntel.phoneNumbers != null) {
                phones.addAll(nerIntel.phoneNumbers);
            }

            if (nerIntel.upiIds != null) {
                upiIds.addAll(nerIntel.upiIds);
            }
        }

        String scamType =
                classifyScam(corpus);

        String incidentDate =
                formatStoredDate(spamDate);

        String reportId =
                "SIRA-"
                        + new SimpleDateFormat(
                        "yyyyMMdd",
                        Locale.getDefault()
                ).format(new Date())
                        + "-"
                        + UUID.randomUUID()
                        .toString()
                        .substring(0, 8)
                        .toUpperCase();

        String threatIndicatorsText =
                buildThreatIndicators(
                        urls,
                        phones,
                        upiIds,
                        scamMessages.size(),
                        spamCount
                );

        String nerArtifactsText =
                buildNerArtifacts(
                        nerIntel,
                        urls,
                        phones,
                        upiIds
                );

        String executiveSummary =
                buildExecutiveSummary(
                        targetNumber,
                        scamType,
                        urls,
                        phones,
                        scamMessages.size(),
                        conversation.size()
                );

        String evidenceLog =
                buildEvidenceLog(scamMessages);

        String conversationSummary =
                buildConversationSummary(conversation);

        String actionableIntel =
                buildActionableIntelligence(
                        urls,
                        phones,
                        upiIds,
                        targetNumber,
                        scamType
                );

        progressLoading.setVisibility(View.GONE);

        txtLoadingStatus.setVisibility(View.GONE);

        layoutReportContent.setVisibility(View.VISIBLE);

        txtReportId.setText(reportId);

        txtIncidentDate.setText(incidentDate);

        txtBriefingTitle.setText(
                scamType.toUpperCase()
                        + " — THREAT INTELLIGENCE DOSSIER"
        );

        txtScamClassification.setText(
                scamType
                        + " | Financial Fraud | Social Engineering"
        );

        txtThreatIndicators.setText(
                threatIndicatorsText
        );

        txtExtractedArtifacts.setText(
                nerArtifactsText
        );

        txtExecutiveSummary.setText(
                executiveSummary
        );

        txtEvidenceLog.setText(
                evidenceLog
        );

        txtConversationSummary.setText(
                conversationSummary
        );

        txtActionableIntelligence.setText(
                actionableIntel
        );

        // SAVE PDF DATA
        PDF_TARGET_NUMBER = targetNumber;
        PDF_REPORT_ID = reportId;
        PDF_INCIDENT_DATE = incidentDate;
        PDF_BRIEFING_TITLE =
                scamType.toUpperCase()
                        + " — THREAT INTELLIGENCE DOSSIER";

        PDF_SCAM_CLASSIFICATION =
                scamType
                        + " | Financial Fraud | Social Engineering";

        PDF_THREAT_INDICATORS =
                threatIndicatorsText;

        PDF_EXTRACTED_ARTIFACTS =
                nerArtifactsText;

        PDF_EXECUTIVE_SUMMARY =
                executiveSummary;

        PDF_EVIDENCE_LOG =
                evidenceLog;

        PDF_CONVERSATION_SUMMARY =
                conversationSummary;

        PDF_ACTIONABLE_INTELLIGENCE =
                actionableIntel;

        SharedPreferences pref =
                getSharedPreferences(
                        "SIRA_REPORT_PREF",
                        MODE_PRIVATE
                );

        SharedPreferences.Editor editor =
                pref.edit();

        editor.putString("PDF_TARGET_NUMBER", targetNumber);
        editor.putString("PDF_REPORT_ID", reportId);
        editor.putString("PDF_INCIDENT_DATE", incidentDate);

        editor.putString("PDF_TITLE",
                txtBriefingTitle.getText().toString());

        editor.putString("PDF_CLASSIFICATION",
                txtScamClassification.getText().toString());

        editor.putString("PDF_THREAT_INDICATORS",
                txtThreatIndicators.getText().toString());

        editor.putString("PDF_EXTRACTED_ARTIFACTS",
                txtExtractedArtifacts.getText().toString());

        editor.putString("PDF_EXECUTIVE_SUMMARY",
                txtExecutiveSummary.getText().toString());

        editor.putString("PDF_EVIDENCE_LOG",
                txtEvidenceLog.getText().toString());

        editor.putString("PDF_CONVERSATION_SUMMARY",
                txtConversationSummary.getText().toString());

        editor.putString("PDF_ACTIONABLE_INTELLIGENCE",
                txtActionableIntelligence.getText().toString());

        editor.apply();
    }

    private Set<String> extractUrls(String corpus) {

        Set<String> found =
                new LinkedHashSet<>();

        Matcher m =
                URL_PATTERN.matcher(corpus);

        while (m.find()) {
            found.add(m.group());
        }

        Matcher dm =
                BARE_DOMAIN_PATTERN.matcher(corpus);

        while (dm.find()) {

            String dom = dm.group();

            boolean alreadyCovered = false;

            for (String u : found) {

                if (u.contains(dom)) {

                    alreadyCovered = true;

                    break;
                }
            }

            if (!alreadyCovered) {
                found.add(dom);
            }
        }

        return found;
    }

    private Set<String> extractPhones(
            String corpus,
            String knownSender
    ) {

        Set<String> found =
                new LinkedHashSet<>();

        if (knownSender != null &&
                !knownSender.isEmpty()) {

            found.add(knownSender);
        }

        Matcher m =
                PHONE_PATTERN.matcher(corpus);

        while (m.find()) {

            String ph =
                    m.group()
                            .replaceAll("[\\s\\-]", "");

            found.add(ph);
        }

        return found;
    }

    private Set<String> extractUpi(String corpus) {

        Set<String> found =
                new LinkedHashSet<>();

        Matcher m =
                UPI_PATTERN.matcher(corpus);

        while (m.find()) {

            String candidate = m.group();

            String domain =
                    candidate.substring(
                                    candidate.indexOf('@') + 1
                            )
                            .toLowerCase();

            if (!LEGIT_EMAIL_DOMAINS.contains(domain)) {

                found.add(candidate);
            }
        }

        return found;
    }

    private String classifyScam(String corpus) {

        String lower =
                corpus.toLowerCase(
                        Locale.getDefault()
                );

        if (lower.contains("kyc")
                || lower.contains("sbi")
                || lower.contains("account")) {

            return "Banking / KYC Phishing Scam";
        }

        if (lower.contains("otp")
                && lower.contains("password")) {

            return "Credential Harvesting Scam";
        }

        if (lower.contains("prize")
                || lower.contains("winner")
                || lower.contains("lottery")) {

            return "Lottery / Prize Scam";
        }

        if (lower.contains("upi")
                || lower.contains("paytm")
                || lower.contains("gpay")) {

            return "UPI Payment Fraud";
        }

        return "SMS Phishing Scam (Smishing)";
    }

    private String buildThreatIndicators(
            Set<String> urls,
            Set<String> phones,
            Set<String> upiIds,
            int msgCount,
            int spamCount
    ) {

        StringBuilder sb =
                new StringBuilder();

        sb.append("URLs:\n");

        for (String u : urls) {
            sb.append("• ").append(u).append("\n");
        }

        sb.append("\nPhones:\n");

        for (String p : phones) {
            sb.append("• ").append(p).append("\n");
        }

        sb.append("\nUPI IDs:\n");

        for (String u : upiIds) {
            sb.append("• ").append(u).append("\n");
        }

        sb.append("\nSpam Messages: ")
                .append(msgCount);

        sb.append("\nTotal Spam Count: ")
                .append(spamCount);

        return sb.toString();
    }

    private String buildNerArtifacts(
            ExtractionOutput.ExtractedIntelligence nerIntel,
            Set<String> urls,
            Set<String> phones,
            Set<String> upiIds
    ) {

        StringBuilder sb =
                new StringBuilder();

        sb.append("URLs:\n")
                .append(urls.toString())
                .append("\n\n");

        sb.append("Phones:\n")
                .append(phones.toString())
                .append("\n\n");

        sb.append("UPI IDs:\n")
                .append(upiIds.toString());

        return sb.toString();
    }

    private String buildExecutiveSummary(
            String sender,
            String scamType,
            Set<String> urls,
            Set<String> phones,
            int msgCount,
            int convTurns
    ) {

        return "A "
                + scamType
                + " was detected from "
                + sender
                + ". "
                + msgCount
                + " scam messages were intercepted. "
                + "SIRA agent engaged across "
                + convTurns
                + " conversation turns.";
    }

    private String buildEvidenceLog(
            List<SmsModel> scamMessages
    ) {

        if (scamMessages.isEmpty()) {
            return "No scam messages recorded.";
        }

        StringBuilder sb =
                new StringBuilder();

        int idx = 1;

        for (SmsModel sms : scamMessages) {

            sb.append("[MSG-")
                    .append(idx++)
                    .append("]\n");

            sb.append(sms.getBody())
                    .append("\n\n");
        }

        return sb.toString();
    }

    private String buildConversationSummary(
            List<ChatMessage> conversation
    ) {

        return "Conversation Turns: "
                + conversation.size();
    }

    private String buildActionableIntelligence(
            Set<String> urls,
            Set<String> phones,
            Set<String> upiIds,
            String sender,
            String scamType
    ) {

        return "Report sender number "
                + sender
                + " to cybercrime.gov.in "
                + "and block all malicious domains.";
    }

    private String formatStoredDate(String raw) {

        if (raw == null || raw.length() != 8) {

            return new SimpleDateFormat(
                    "dd MMM yyyy",
                    Locale.getDefault()
            ).format(new Date());
        }

        try {

            Date d =
                    new SimpleDateFormat(
                            "yyyyMMdd",
                            Locale.getDefault()
                    ).parse(raw);

            return new SimpleDateFormat(
                    "dd MMM yyyy",
                    Locale.getDefault()
            ).format(d);

        } catch (Exception e) {

            return raw;
        }
    }
}