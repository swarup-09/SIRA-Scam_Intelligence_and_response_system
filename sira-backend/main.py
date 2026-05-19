import os
import re
import json
import hashlib
import numpy as np
import spacy
import networkx as nx
from typing import List, Optional
from fastapi import FastAPI, HTTPException
from pydantic import BaseModel, Field
from google import genai
from google.genai import types
from sklearn.ensemble import IsolationForest
from crewai import Agent, Task, Crew, Process
from sentence_transformers import SentenceTransformer
from langdetect import detect, DetectorFactory
from dotenv import load_dotenv

# Set seed for consistent language detection
DetectorFactory.seed = 0
load_dotenv()

# ==========================================
# 0. INITIALIZATION & SETUP
# ==========================================

app = FastAPI(
    title="S.I.R.A API",
    description="Scam Intelligence and Response Agent - Complete ML Backend",
    version="1.0.0"
)

# Hybrid LLM Strategy: Gemini for fast detection, Cohere for complex baiting
detection_llm = "gemini/ "  
baiting_llm = "cohere/command-a-03-2025" # High-performance agentic model

try:
    client = genai.Client()
except Exception as e:
    print(f"Warning: Gemini API initialization issue. {e}")

# Load NLP Models for extraction
try:
    nlp = spacy.load("en_core_web_sm")
except OSError:
    nlp = None
    print("Warning: spaCy model not found.")

# Initialize Anomaly Detection
mock_training_data = np.random.rand(100, 2)
iso_forest = IsolationForest(contamination=0.1, random_state=42)
iso_forest.fit(mock_training_data)

# ==========================================
# SCAMMER BLACKLIST (session-level memory)
# Key: sender_id (str), Value: confirmed scam_type (str)
# Once a sender is confirmed as a scammer, ALL future messages
# from them are analyzed with elevated suspicion.
# ==========================================
scammer_blacklist: dict[str, str] = {}

# ==========================================
# 1. MODULE: ENSEMBLE DETECTION
# ==========================================

class MetaData(BaseModel):
    typing_speed_wpm: float = Field(default=40.0)
    is_copy_pasted: bool = Field(default=False)
    sender_id: str = Field(default="unknown")

class MessageInput(BaseModel):
    text: str
    conversationHistory: List[dict] = []
    behavioral_metrics: MetaData

class DetectionOutput(BaseModel):
    scamDetected: bool
    finalConfidenceScore: float
    scamType: str
    breakdown: dict

def get_llm_intent_score(text: str, history: List[dict], sender_id: str = "unknown") -> tuple[float, str]:
    """Semantic analysis using Gemini Flash. Returns (confidence, scam_type).
    
    If the sender is already in the blacklist, injects confirmed-scam context
    into the system prompt so the model evaluates follow-up messages correctly.
    """
    # --- Blacklist context injection ---
    blacklist_context = ""
    if sender_id in scammer_blacklist:
        confirmed_type = scammer_blacklist[sender_id]
        blacklist_context = (
            f"\n\nCRITICAL CONTEXT: This sender ({sender_id}) has already been CONFIRMED as a "
            f"{confirmed_type} scammer in a previous message. You MUST treat this message as part "
            f"of an ongoing scam conversation. Even if the current message seems casual or helpful, "
            f"it is a continuation of the scam. Score accordingly: minimum confidence 0.75, "
            f"type must be {confirmed_type}."
        )

    system_instruction = (
        "You are an expert Fraud Detection Agent specializing in Indian scams. "
        "Your job is to score how likely a message is a scam, NOT to flag every message as suspicious.\n\n"
        "SCORING RULES (follow strictly):\n"
        "- Casual greetings like 'Hi', 'Hello', 'How are you', 'Ok', 'Thanks' are ALWAYS SAFE. confidence=0.02, type=SAFE.\n"
        "- Normal conversational messages with no financial request or urgency are SAFE. confidence <= 0.15.\n"
        "- Mild hints of urgency or unverified claims: confidence 0.30-0.55.\n"
        "- Clear scam indicators (OTP request, fake credit alert, suspicious link, KYC threat): confidence 0.70-1.0.\n\n"
        "SCAM TYPES: OTP_SCAM, LOTTERY_FRAUD, KYC_FRAUD, PHISHING_LINK, IMPERSONATION, SAFE.\n\n"
        "The text may be in English, Hindi, Marathi, or other Indian languages — analyze accordingly.\n\n"
        "Think step by step before scoring, then output ONLY valid JSON with keys 'confidence' (float 0.0-1.0) and 'type' (string)."
        + blacklist_context
    )
    try:
        response = client.models.generate_content(
            model='gemini-3-flash-preview',
            contents=f"Analyze this message for scam intent: {text}",
            config=types.GenerateContentConfig(
                system_instruction=system_instruction,
                response_mime_type="application/json",
                temperature=0.1  # Low temp = deterministic, consistent scoring
            ),
        )
        data = json.loads(response.text)
        confidence = float(data.get("confidence", 0.0))
        scam_type = data.get("type", "Unknown")

        # Consistency guard: if the model itself says SAFE, confidence must be low.
        # Prevents contradictory state: scamDetected=True + type=SAFE.
        # Exception: blacklisted senders cannot be marked SAFE.
        if scam_type.upper() == "SAFE" and sender_id not in scammer_blacklist:
            confidence = min(confidence, 0.05)

        return confidence, scam_type
    except:
        # Fallback keyword logic[cite: 2]
        risky_keywords = ["urgent", "verify", "kyc", "suspended", "expire", "immediately", "block", "account"]
        if any(word in text.lower() for word in risky_keywords):
            return 0.8, "Fallback Analysis (Risky Keywords)"
        # Blacklisted sender fallback: never return SAFE
        if sender_id in scammer_blacklist:
            return 0.85, scammer_blacklist[sender_id]
        return 0.05, "SAFE"

@app.post("/api/v1/advanced_detect", response_model=DetectionOutput, tags=["Module 1: Detection"])
async def ensemble_detection(payload: MessageInput):
    sender_id = payload.behavioral_metrics.sender_id

    # Pass sender_id so the LLM gets blacklist context if applicable
    llm_score, scam_type = get_llm_intent_score(payload.text, payload.conversationHistory, sender_id)
    bio_score = 0.4 if payload.behavioral_metrics.is_copy_pasted else 0.1
    gnn_score = 0.9 if "suspicious" in sender_id.lower() else 0.2
    
    # Weighted math for sensitivity[cite: 2]
    final_score = (llm_score * 0.50) + (gnn_score * 0.20) + (bio_score * 0.15) + (0.15 * 0.1)

    # --- Blacklist override: confirmed scammer's score never drops below 0.75 ---
    if sender_id in scammer_blacklist:
        final_score = max(final_score, 0.75)
        scam_type = scammer_blacklist[sender_id]  # Keep the original confirmed type

    is_scam = final_score >= 0.40

    # --- Update blacklist when a new scam is confirmed ---
    if is_scam and sender_id != "unknown" and sender_id not in scammer_blacklist:
        scammer_blacklist[sender_id] = scam_type
        print(f"[BLACKLIST] Sender '{sender_id}' added as confirmed {scam_type} scammer.")
    
    print(f"scamDetected={is_scam}, finalConfidenceScore={round(final_score, 3)}, blacklisted={sender_id in scammer_blacklist}")

    return DetectionOutput(
        scamDetected=is_scam,
        finalConfidenceScore=round(final_score, 3),
        scamType=scam_type if is_scam else "Safe",
        breakdown={"llm_score": llm_score, "gnn_score": gnn_score, "bio_score": bio_score}
    )

# ==========================================
# 1b. MODULE: BLACKLIST MANAGEMENT (Real-time visibility)
# ==========================================

class BlacklistEntry(BaseModel):
    sender_id: str
    scam_type: str

class BlacklistStatus(BaseModel):
    total_blacklisted: int
    entries: List[BlacklistEntry]

@app.get("/api/v1/blacklist", response_model=BlacklistStatus, tags=["Module 1: Detection"])
async def get_blacklist():
    """
    Returns the current in-memory scammer blacklist in real time.
    Use this in /api/docs to monitor which senders have been flagged
    as confirmed scammers during this server session.
    """
    entries = [BlacklistEntry(sender_id=sid, scam_type=stype) for sid, stype in scammer_blacklist.items()]
    print(f"[BLACKLIST] Current state ({len(entries)} entries): {scammer_blacklist}")
    return BlacklistStatus(total_blacklisted=len(entries), entries=entries)

@app.delete("/api/v1/blacklist/{sender_id}", tags=["Module 1: Detection"])
async def remove_from_blacklist(sender_id: str):
    """
    Manually removes a sender from the blacklist (e.g. to correct a false positive).
    """
    if sender_id not in scammer_blacklist:
        raise HTTPException(status_code=404, detail=f"Sender '{sender_id}' not found in blacklist.")
    removed_type = scammer_blacklist.pop(sender_id)
    print(f"[BLACKLIST] Sender '{sender_id}' manually removed (was: {removed_type}).")
    return {"message": f"Sender '{sender_id}' removed from blacklist.", "was_scam_type": removed_type}

@app.post("/api/v1/blacklist", tags=["Module 1: Detection"])
async def add_to_blacklist(entry: BlacklistEntry):
    """
    Manually adds a sender to the blacklist with a specified scam type.
    Useful for pre-flagging known scammer numbers before any message is received.
    """
    scammer_blacklist[entry.sender_id] = entry.scam_type
    print(f"[BLACKLIST] Sender '{entry.sender_id}' manually added as {entry.scam_type}.")
    return {"message": f"Sender '{entry.sender_id}' added to blacklist as {entry.scam_type}."}

# ==========================================
# 2. MODULE: AGENTIC BAITING (COHERE INTEGRATED)
# ==========================================

class MessageDict(BaseModel):
    role: str
    content: str

class BaitInput(BaseModel):
    conversationHistory: List[MessageDict]
    detectedScamType: str
    victimPersona: str = "Mrs. Sharma, an anxious 65-year-old grandmother."

class BaitOutput(BaseModel):
    generatedText: str
    strategicReasoning: str
# --- HELPER FUNCTION (Fixes Pydantic Serialization Warning) ---
# Language code → human-readable name map for common Indian + global languages
_LANG_NAMES = {
    "hi": "Hindi",
    "mr": "Marathi",
    "ta": "Tamil",
    "te": "Telugu",
    "kn": "Kannada",
    "gu": "Gujarati",
    "bn": "Bengali",
    "pa": "Punjabi",
    "ml": "Malayalam",
    "ur": "Urdu",
    "en": "English",
}

def detect_language(history: List[MessageDict]) -> str:
    """
    Detects the language of the most recent scammer/user message.
    Returns a human-readable language name (e.g. 'Hindi', 'Marathi').
    Falls back to 'English' on any error.
    """
    # Try the last message first, then fall back to the full history
    for msg in reversed(history):
        try:
            code = detect(msg.content)
            return _LANG_NAMES.get(code, code.upper())  # e.g. 'hi' → 'Hindi'
        except Exception:
            continue
    return "English"


def run_sira_crew(persona: str, history_str: str, reply_language: str = "English"):
    """
    Module-level helper with strict length constraints to ensure 
    realistic, concise baiting responses. 
    Responds in `reply_language` to match the language of the incoming SMS.
    """
    lang_instruction = (
        f"IMPORTANT: You MUST write your output entirely in {reply_language}. "
        f"Do NOT switch to English. Every word must be in {reply_language}."
    )

    strategist = Agent(
        role='Undercover Fraud Investigator',
        goal=(
            f'Analyze the scam and provide a 1-sentence tactical instruction to keep the scammer talking. '
            f'{lang_instruction}'
        ),
        backstory=(
            'You are a cybercrime expert. Your goal is to keep the conversation brief and focused on '
            'a single technical obstacle so the scammer reveals more data.'
        ),
        llm=baiting_llm,
        allow_delegation=False,
        verbose=False
    )

    bait_agent = Agent(
        role='Sting Actor',
        goal=(
            f'Act as {persona} and send a SHORT, realistic reply (max 2 sentences). '
            f'{lang_instruction}'
        ),
        backstory=(
            f'You are an undercover actor playing: {persona}. Real people send short messages. '
            f'Do not over-explain. Focus on one problem (e.g., the link won\'t open). '
            f'Use occasional typos. {lang_instruction}'
        ),
        llm=baiting_llm,
        allow_delegation=False,
        verbose=False
    )

    analyze_task = Task(
        description=(
            f"Analyze history:\n{history_str}\n"
            f"Identify the next step to stall the scammer without being suspicious.\n"
            f"{lang_instruction}"
        ),
        expected_output=f"A single tactical instruction written in {reply_language}.",
        agent=strategist
    )

    draft_task = Task(
        description=(
            f"Draft a response matching the strategy.\n"
            f"Persona: {persona}\n"
            f"CRITICAL: Limit to 25 words. DO NOT use quotation marks around the message.\n"
            f"{lang_instruction}\n"
            f"History:\n{history_str}"
        ),
        expected_output=f"A realistic, short text message in {reply_language} without any quotation marks.",
        agent=bait_agent
    )

    crew = Crew(
        agents=[strategist, bait_agent],
        tasks=[analyze_task, draft_task],
        process=Process.sequential,
        max_rpm=2
    )

    crew.kickoff()
    return str(draft_task.output.raw), str(analyze_task.output.raw)
# --- FASTAPI ROUTE ---
@app.post("/api/v1/generate_agentic_bait", response_model=BaitOutput, tags=["Module 2: Baiting"])
async def generate_bait(payload: BaitInput):
    try:
        # Detect language from the conversation so we can reply in the same language
        reply_language = detect_language(payload.conversationHistory)
        print(f"[Baiting] Detected language: {reply_language}")

        # Convert history into a clean string for the agents to read[cite: 2]
        history_str = "\n".join([f"[{m.role}]: {m.content}" for m in payload.conversationHistory])

        # Execute the helper function with language awareness
        bait_text, strategic_reasoning = run_sira_crew(payload.victimPersona, history_str, reply_language)
        return BaitOutput(
            generatedText=bait_text.strip(),
            strategicReasoning=strategic_reasoning.strip()
        )

    except Exception as e:
        # Graceful stall fallback for quota or connection issues[cite: 1, 2]
        if "429" in str(e) or "quota" in str(e).lower():
            return BaitOutput(
                generatedText="Oh, I'm sorry... my phone is acting so slow today. Can you please tell me again what I need to do?",
                strategicReasoning="SYSTEM_STALL: API Quota exceeded. Stalling to maintain character."
            )
        raise HTTPException(status_code=500, detail=str(e))
# ==========================================
# 3. MODULE: HYBRID EXTRACTION
# ==========================================

class ExtractionInput(BaseModel):
    scammerMessage: str

class IntelligenceData(BaseModel):
    upi_ids: List[str]
    phone_numbers: List[str]
    named_entities: List[str]

class ExtractionOutput(BaseModel):
    extractedIntelligence: IntelligenceData
    zkp_hash: str

@app.post("/api/v1/extract_intelligence", response_model=ExtractionOutput, tags=["Module 3: Extraction"])
async def extract_intelligence(payload: ExtractionInput):
    text = payload.scammerMessage
    # Regex for UPIs and Indian phone numbers[cite: 2]
    upis = re.findall(r'[a-zA-Z0-9.\-_]{2,256}@[a-zA-Z]{2,64}', text)
    phones = re.findall(r'(?:\+91|91)?\s?[6-9]\d{9}', text)

    entities = []
    if nlp:
        doc = nlp(text)
        entities = list(set([f"{ent.text} ({ent.label_})" for ent in doc.ents if ent.label_ in ["PERSON", "ORG"]]))

    intel = IntelligenceData(upi_ids=upis, phone_numbers=phones, named_entities=entities)
    # Simulation of ZKP hash for data integrity[cite: 2]
    critical_data = "".join(upis + phones)
    zkp = hashlib.sha256(critical_data.encode('utf-8')).hexdigest() if critical_data else "NO_DATA"

    return ExtractionOutput(extractedIntelligence=intel, zkp_hash=zkp)

# ==========================================
# 6. MODULE: REPORT GENERATION
# ==========================================

class ReportInput(BaseModel):
    scam_type: str
    extracted_data: IntelligenceData
    graph_connections_found: int

class ReportOutput(BaseModel):
    briefing_title: str
    executive_summary: str
    actionable_intelligence: str

@app.post("/api/v1/generate_report", response_model=ReportOutput, tags=["Module 6: Report Generation"])
async def generate_final_report(payload: ReportInput):
    system_instruction = "You are an automated Cyber Intelligence Reporting Agent. Output JSON: briefing_title, executive_summary, actionable_intelligence."
    prompt = f"Scam Type: {payload.scam_type}. Data Found: {payload.extracted_data}."

    try:
        response = client.models.generate_content(
            model='gemini-2.0-flash',
            contents=prompt,
            config=types.GenerateContentConfig(system_instruction=system_instruction, response_mime_type="application/json", temperature=0.2),
        )
        return ReportOutput(**json.loads(response.text))
    except Exception as e:
        raise HTTPException(status_code=500, detail=str(e))