<div align="center">

<img src="Sira_frontend/SIRA/app/src/main/ic_launcher-playstore.png" width="120" alt="SIRA Logo"/>

# S.I.R.A — Scam Intelligence and Response Agent

**An AI-powered, agentic system that detects, analyzes, and counteracts SMS scams in real time.**

[![Android](https://img.shields.io/badge/Platform-Android-3DDC84?logo=android&logoColor=white)](https://developer.android.com)
[![FastAPI](https://img.shields.io/badge/Backend-FastAPI-009688?logo=fastapi&logoColor=white)](https://fastapi.tiangolo.com)
[![Gemini](https://img.shields.io/badge/AI-Google%20Gemini-4285F4?logo=google&logoColor=white)](https://ai.google.dev)
[![CrewAI](https://img.shields.io/badge/Agents-CrewAI-FF6B6B)](https://www.crewai.com)
[![Cohere](https://img.shields.io/badge/LLM-Cohere%20Command--A-39594A)](https://cohere.com)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

</div>

---

## 📖 Overview

**S.I.R.A** (Scam Intelligence and Response Agent) is a full-stack, AI-driven application that protects users — especially vulnerable populations — from SMS-based scams prevalent in India. It combines an **Android SMS client** with a **multi-agent FastAPI backend** to provide:

- 🛡️ **Real-time scam detection** using Gemini LLM + ML ensemble
- 🎭 **Agentic scam baiting** using a CrewAI multi-agent crew powered by Cohere Command-A
- 🔍 **Intelligence extraction** of UPI IDs, phone numbers, and named entities
- 📊 **Automated cyber-intelligence report generation**
- 🚫 **Persistent scammer blacklisting** across a session

---

## 🏗️ Architecture

```
┌─────────────────────────────────────────────────────────┐
│                   SIRA Android App                       │
│  ┌──────────┐ ┌──────────┐ ┌───────────┐ ┌──────────┐  │
│  │  Inbox   │ │  Chat /  │ │  Manual   │ │ Reports  │  │
│  │Fragment  │ │  Baiting │ │   Check   │ │Fragment  │  │
│  └────┬─────┘ └────┬─────┘ └─────┬─────┘ └────┬─────┘  │
│       └────────────┴─────────────┴─────────────┘        │
│                    Retrofit 2 (HTTP)                      │
└──────────────────────────┬──────────────────────────────┘
                           │ REST API (JSON)
┌──────────────────────────▼──────────────────────────────┐
│               FastAPI Backend (S.I.R.A API)              │
│                                                          │
│  ┌─────────────────┐  ┌──────────────────────────────┐  │
│  │  Module 1       │  │  Module 2                    │  │
│  │  Ensemble       │  │  Agentic Baiting             │  │
│  │  Detection      │  │  (CrewAI + Cohere Command-A) │  │
│  │  ─────────────  │  │  ──────────────────────────  │  │
│  │  Gemini Flash   │  │  Strategist Agent            │  │
│  │  IsolationForest│  │  Sting Actor Agent           │  │
│  │  Biometric Score│  │  Language Detection          │  │
│  │  GNN Score      │  └──────────────────────────────┘  │
│  │  Blacklist      │  ┌──────────────────────────────┐  │
│  └─────────────────┘  │  Module 3 & 6               │  │
│                        │  Intel Extraction + Reports  │  │
│                        │  spaCy NER + Regex + Gemini  │  │
│                        └──────────────────────────────┘  │
└──────────────────────────────────────────────────────────┘
```

---

## ✨ Key Features

### 🛡️ Module 1 — Ensemble Scam Detection
An ensemble of four independent signals is fused to produce a final confidence score:

| Signal | Weight | Description |
|--------|--------|-------------|
| **LLM Intent Score** | 50% | Gemini Flash analyzes message semantics with Indian scam context |
| **GNN Network Score** | 20% | Sender-graph anomaly heuristic |
| **Biometric Score** | 15% | Copy-paste detection from metadata |
| **Baseline** | 15% | Statistical prior |

- **Blacklist system**: Once a sender is confirmed as a scammer, all future messages from that number are automatically flagged (minimum confidence 0.75), even if individual messages seem harmless.
- Supports **English, Hindi, Marathi, Tamil, Telugu, Gujarati**, and other Indian languages.

### 🎭 Module 2 — Agentic Scam Baiting
A two-agent CrewAI crew impersonates a vulnerable victim to waste scammers' time and extract intelligence:

- **Strategist Agent**: Plans the next conversation move to keep the scammer engaged.
- **Sting Actor Agent**: Generates a short, realistic reply in the **same language** as the scam message.
- Powered by **Cohere Command-A-03-2025**, a high-performance agentic LLM.
- Automatic language detection ensures multilingual baiting.

### 🔍 Module 3 — Hybrid Intelligence Extraction
- Regex extraction of **UPI IDs** and **Indian phone numbers**
- **spaCy NER** for PERSON and ORG named entities
- **ZKP-style SHA-256 hash** for data integrity verification

### 📋 Module 6 — Cyber Intelligence Report Generation
- Automated report generation using Gemini 2.0 Flash
- Produces: `briefing_title`, `executive_summary`, `actionable_intelligence`
- Reports are rendered as **PDF** inside the Android app

---

## 📱 Android Frontend

**Package**: `com.example.sira`  
**Language**: Java  
**Min SDK**: 26 (Android 8.0)

### Screens & Fragments

| Component | Description |
|-----------|-------------|
| `MainActivity` | Bottom navigation host (Inbox, SIRA Agent, Reports) |
| `InboxFragment` | SMS inbox with real-time scam detection badges |
| `MessageDetailActivity` | Full conversation view with detection + baiting UI |
| `SiraFragment` | SIRA agent chat interface (agentic baiting mode) |
| `ManualCheckActivity` | Manually paste a message for on-demand analysis |
| `ReportsFragment` | List of all generated cyber-intelligence reports |
| `ReportDetailActivity` | Full report view with PDF export |
| `FamilySetupActivity` | Configure family member profiles |

### Key Libraries (Android)

- **Retrofit 2** — REST API communication with SIRA backend
- **OkHttp 3** — HTTP client with logging interceptor
- **Gson** — JSON serialization/deserialization
- **AndroidX Navigation** — Fragment navigation

---

## ⚙️ Backend Setup

### Prerequisites

- Python **3.10+**
- pip

### Installation

```bash
# 1. Clone the repository
git clone https://github.com/swarup-09/SIRA-Scam_Intelligence_and_response_system.git
cd SIRA-Scam_Intelligence_and_response_system

# 2. Go to the backend directory
cd sira-backend

# 3. Create and activate a virtual environment
python -m venv venv
# Windows:
venv\Scripts\activate
# macOS/Linux:
source venv/bin/activate

# 4. Install dependencies
pip install -r requirements.txt

# 5. Download the spaCy NLP model
python -m spacy download en_core_web_sm

# 6. Configure environment variables
cp .env.example .env
# Edit .env and fill in your API keys (see .env.example)
```

### Running the Server

```bash
uvicorn main:app --reload --host 0.0.0.0 --port 8000
```

The interactive API documentation is available at:
- **Swagger UI**: `http://localhost:8000/api/docs` → `http://localhost:8000/docs`
- **ReDoc**: `http://localhost:8000/redoc`

---

## 🔑 API Reference

### Base URL
```
http://<your-server-ip>:8000
```

### Endpoints

| Method | Endpoint | Module | Description |
|--------|----------|--------|-------------|
| `POST` | `/api/v1/advanced_detect` | Detection | Ensemble scam detection with blacklist |
| `GET` | `/api/v1/blacklist` | Detection | View all blacklisted senders |
| `POST` | `/api/v1/blacklist` | Detection | Manually add a sender to blacklist |
| `DELETE` | `/api/v1/blacklist/{sender_id}` | Detection | Remove a sender from blacklist |
| `POST` | `/api/v1/generate_agentic_bait` | Baiting | Generate a multilingual bait reply |
| `POST` | `/api/v1/extract_intelligence` | Extraction | Extract UPIs, phones, entities + ZKP hash |
| `POST` | `/api/v1/generate_report` | Report | Generate a cyber-intelligence briefing |

#### Detection Request Example
```json
POST /api/v1/advanced_detect
{
  "text": "Dear customer, your KYC is expiring. Click here immediately to avoid account suspension.",
  "conversationHistory": [],
  "behavioral_metrics": {
    "typing_speed_wpm": 40.0,
    "is_copy_pasted": true,
    "sender_id": "+919876543210"
  }
}
```

#### Detection Response Example
```json
{
  "scamDetected": true,
  "finalConfidenceScore": 0.782,
  "scamType": "KYC_FRAUD",
  "breakdown": {
    "llm_score": 0.92,
    "gnn_score": 0.2,
    "bio_score": 0.4
  }
}
```

---

## 🔐 Environment Variables

Create a `.env` file in `sira-backend/` (see `.env.example`):

| Variable | Required | Description |
|----------|----------|-------------|
| `GOOGLE_API_KEY` | ✅ | Google Gemini API key (detection + report generation) |
| `COHERE_API_KEY` | ✅ | Cohere API key (baiting via CrewAI + LiteLLM) |
| `HF_TOKEN` | ⚠️ Optional | Hugging Face token (for sentence-transformers downloads) |

> ⚠️ **Never commit your `.env` file.** It is listed in `.gitignore`.

---

## 📂 Project Structure

```
SIRA/
├── README.md
├── .gitignore
│
├── sira-backend/                   # FastAPI Python backend
│   ├── main.py                     # All API endpoints & agent logic
│   ├── requirements.txt            # Python dependencies
│   ├── .env.example                # Template for environment variables
│   └── .env                        # ← NOT committed (gitignored)
│
└── Sira_frontend/
    └── SIRA/                       # Android Studio project
        ├── build.gradle.kts
        ├── settings.gradle.kts
        ├── gradle.properties
        ├── gradlew / gradlew.bat
        └── app/
            ├── build.gradle.kts
            └── src/main/
                ├── AndroidManifest.xml
                ├── java/com/example/sira/
                │   ├── MainActivity.java
                │   ├── InboxFragment.java
                │   ├── SiraFragment.java
                │   ├── MessageDetailActivity.java
                │   ├── ManualCheckActivity.java
                │   ├── ReportsFragment.java
                │   ├── SiraEngine.java         # Core detection orchestrator
                │   ├── AgentBaitManager.java   # Baiting API wrapper
                │   ├── RetrofitClient.java     # HTTP client config
                │   ├── SiraApiService.java     # Retrofit API interface
                │   └── ... (other models & adapters)
                └── res/                        # Layouts, drawables, strings
```

---

## 🧠 Tech Stack

| Layer | Technology |
|-------|-----------|
| **Android Frontend** | Java, Retrofit 2, OkHttp, Gson, AndroidX |
| **Backend Framework** | FastAPI, Uvicorn, Pydantic |
| **Primary LLM** | Google Gemini Flash (detection & reports) |
| **Agentic LLM** | Cohere Command-A-03-2025 (baiting) |
| **Agent Framework** | CrewAI + LiteLLM |
| **ML / Anomaly** | scikit-learn (IsolationForest), NumPy |
| **NLP / NER** | spaCy (en_core_web_sm) |
| **Language Detection** | langdetect |
| **Embeddings** | sentence-transformers (reserved) |
| **Graph Analysis** | NetworkX (reserved) |

---

## 🚧 Known Limitations & Future Work

- The **GNN score** is currently a heuristic placeholder; a full graph neural network will be integrated in a future release.
- The **scammer blacklist** is in-memory only (session-scoped); a persistent database (e.g., SQLite, Redis) is planned.
- The **sentence-transformers** and **networkx** modules are imported but reserved for future semantic clustering features.

---

## 📄 License

This project is licensed under the **MIT License** — see the [LICENSE](LICENSE) file for details.

---

## 👥 Collaborators

<table>
  <tr>
    <td align="center">
      <a href="https://github.com/swarup-09">
        <img src="https://github.com/swarup-09.png" width="80" style="border-radius:50%"/><br/>
        <b>Swarup</b><br/>
        <sub>@swarup-09</sub>
      </a>
    </td>
    <td align="center">
      <a href="https://github.com/KavitaKharade-08">
        <img src="https://github.com/KavitaKharade-08.png" width="80" style="border-radius:50%"/><br/>
        <b>Kavita Kharade</b><br/>
        <sub>@KavitaKharade-08</sub>
      </a>
    </td>
    <td align="center">
      <a href="https://github.com/Prashantpowar45">
        <img src="https://github.com/Prashantpowar45.png" width="80" style="border-radius:50%"/><br/>
        <b>Prashant Powar</b><br/>
        <sub>@Prashantpowar45</sub>
      </a>
    </td>
    <td align="center">
      <a href="https://github.com/prathmeshatgit">
        <img src="https://github.com/prathmeshatgit.png" width="80" style="border-radius:50%"/><br/>
        <b>Prathmesh</b><br/>
        <sub>@prathmeshatgit</sub>
      </a>
    </td>
    <td align="center">
      <a href="https://github.com/satyammali86">
        <img src="https://github.com/satyammali86.png" width="80" style="border-radius:50%"/><br/>
        <b>Satyam Mali</b><br/>
        <sub>@satyammali86</sub>
      </a>
    </td>
  </tr>
</table>

---

<div align="center">
  <i>Built to protect people from scams using the power of AI agents.</i>
</div>
