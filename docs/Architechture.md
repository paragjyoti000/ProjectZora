                         +----------------------+
                         |      MainActivity    |
                         +----------+-----------+
                                    |
                                    v
                         +----------------------+
                         |  AssistantManager    |
                         +----------+-----------+
                                    |
                +-------------------+--------------------+
                |                   |                    |
                v                   v                    v
        Conversation         Intent Analyzer      Context Manager
                |                   |                    |
                +-------------------+--------------------+
                                    |
                                    v
                         +----------------------+
                         |   AssistantPipeline  |
                         +----------+-----------+
                                    |
          +-------------------------+--------------------------+
          |             |              |            |           |
          v             v              v            v           v
     Rule Engine   Action Router   LLM Engine   Memory    Plugin Manager
          |                             |
          |                             |
    Local Commands                 Gemma.cpp

---

                   ┌──────────────────────┐
                   │      Android UI      │
                   │  Compose + Widgets   │
                   └──────────┬───────────┘
                              │
                   ┌──────────▼───────────┐
                   │   Foreground Service │
                   │   Wake Word Engine   │
                   └──────────┬───────────┘
                              │
                         Audio Pipeline
                              │
          ┌───────────────────┼───────────────────┐
          │                   │                   │
          ▼                   ▼                   ▼
      STT Engine         Zora Brain         TTS Engine

(Android/Whisper) (Planning Core) (Android/IndexTTS)
│
Capability Registry
│
Plugin Manager
│
┌──────────────┬──────────────┬──────────────┐
▼ ▼ ▼
Android Plugin Accessibility Shizuku Plugin
│
▼
Android Framework
