# Project Zora

Project Zora is a local-first, voice-enabled Android personal AI assistant.
Zora combines speech input, on-device GGUF inference, conversation memory,
structured task planning, Android skills, and text-to-speech in a Jetpack
Compose interface.

- **App:** Zora
- **Version:** 0.2.0
- **Platform:** Android
- **Application ID:** `com.projectzora.app`
- **Minimum SDK:** 30
- **Primary stack:** Kotlin, Jetpack Compose, llama.cpp, C/C++/JNI, CMake
- **Model format:** GGUF
- **Native ABI:** `arm64-v8a`

See [Project-Zora-Requirements.md](docs/Project-Zora-Requirements.md) for the
full product requirements and technical specification.

## Vision

Zora is intended to understand natural-language requests, retain useful
conversation context, plan actions, execute allowlisted Android skills, and
report actual outcomes through text and speech.

The project prioritizes:

- On-device inference for privacy and offline use
- Natural-language voice and text input through one assistant pipeline
- Local GGUF model selection without source-code changes
- Permission-aware, validated device actions
- Low idle resource usage
- Honest reporting of action success and failure
- Recovery from missing models, malformed model output, and unavailable voice or
  device services

## Features

### Implemented foundation

- Jetpack Compose chat UI
- Chat and Settings navigation
- Android speech recognition entry point
- `AssistantManager` processing pipeline
- `GammaBrain` LLM integration
- Structured `BrainResponse` and action models
- Working and conversation memory components
- Task planning and execution components
- Skill and capability registry
- App launcher skill
- llama.cpp JNI/native integration
- GGUF model loading through `LlamaEngine`
- SharedPreferences-backed settings repository
- SAF model-folder picker
- GGUF import from a selected folder into app storage
- Settings route and back navigation

### Planned capabilities

- Complete model status, import feedback, and configuration controls
- Typed-message composer and generation indicators
- Token-budget-aware prompt history
- TTS integration and interruption control
- Battery, time, volume, web search, and settings-panel skills
- Sensitive-action confirmation
- Local long-term memory controls
- Configurable wake word and foreground listening
- Accessibility, Notification Listener, and Shizuku integrations

Modern Android restricts several system operations. Zora should use public APIs,
settings panels, or explicitly authorized integrations rather than attempting
unrestricted control.

## Architecture

```text
app/
  src/main/java/com/projectzora/
    MainActivity.kt
    assistant/       Brain, memory, planning, skills, and execution
    core/            Service locator, Android SDK helpers, and shared models
    data/            Settings, repository, and model import
    llm/             Project LLM abstraction and llama.cpp integration
    ui/              Compose chat, settings, navigation, and theme
    voice/           Speech recognition and text-to-speech interfaces
third_party/
  llama/
    src/main/cpp/    JNI bridge and llama.cpp sources
    src/main/java/   Public AiChat and InferenceEngine APIs
docs/
  Project-Zora-Requirements.md
```

The app uses the public third-party llama API:

```kotlin
import com.arm.aichat.AiChat
import com.arm.aichat.InferenceEngine

val engine: InferenceEngine = AiChat.getInferenceEngine(context)
```

Do not import `com.arm.aichat.internal` from app code. Its classes are library
implementation details.

## Assistant pipeline

1. Capture text or recognized speech.
2. Add the request to shared conversation memory.
3. Build a concise prompt with relevant memory and context.
4. Generate one structured JSON response with the Llama engine.
5. Parse and validate the response.
6. Convert zero or more actions into an ordered task plan.
7. Execute validated capabilities through the skill manager.
8. Return and optionally speak the response according to `ResponseMode`.

The conceptual brain response format is:

```json
{
  "reply": "Opening YouTube.",
  "responseMode": "NORMAL",
  "actions": [
    {
      "capability": "launch_app",
      "parameters": {
        "appName": "YouTube"
      }
    }
  ]
}
```

When no action is needed, `actions` must be `[]`. LLM-generated actions are
untrusted and must be allowlisted and validated before execution.

## Model setup

Zora expects a local GGUF language model. The intended primary model is
`gemma-4-E2B-it-Q3_K_M.gguf` (often referred to informally as "Gamma").

To use a model:

1. Open Zora.
2. Tap the Settings icon.
3. Tap **Select GGUF Model**.
4. Choose a folder containing a `.gguf` file.
5. Zora copies the first discovered GGUF file from that folder into:
   `context.filesDir/models/<model-name>.gguf`.
6. Zora saves the folder URI, local model path, and model name.

SAF `content://` URIs are not native filesystem paths. Zora imports the model
before passing a normal file path to llama.cpp.

The current fallback in `LlamaEngine` looks for:

```text
ZoraAI/Models/llama-3.2-1b-instruct-q4_k_m.gguf
```

The normal workflow should use the model selected in Settings rather than
editing source code or relying on an external developer-only path.

## Build requirements

- Windows, macOS, or Linux
- JDK 17
- Android SDK 37
- Android NDK `30.0.15729638 rc2`
- CMake `4.1.2`
- An `arm64-v8a` Android device or emulator
- Internet access for the first Gradle/SDK dependency resolution

Verify local SDK and NDK locations in `local.properties` if Gradle cannot
resolve the Android toolchain.

## Build and run

From the repository root:

```powershell
.\gradlew.bat :app:assembleDebug
```

Install the debug APK:

```powershell
adb install -r app\build\outputs\apk\debug\app-debug.apk
```

Run the app module tests:

```powershell
.\gradlew.bat testDebugUnitTest
```

## Permissions

Zora currently requests or references:

- `RECORD_AUDIO` for speech recognition
- `READ_EXTERNAL_STORAGE`, with a maximum SDK declaration of 32
- `MANAGE_EXTERNAL_STORAGE` as a manifest entry

Microphone access is optional for text chat. SAF model selection is preferred
for model import and should not require unrestricted external-storage access.
The app should explain permissions before requesting them and remain usable
when STT or TTS is unavailable.

## Development status

The project has a working native and application foundation, but the first usable
milestone is still in progress. The roadmap and acceptance criteria are tracked
in the [requirements document](docs/Project-Zora-Requirements.md).

Current areas that need verification or completion include:

- Clean launch and no-model-selected recovery
- Full Settings configuration and model reload feedback
- Removal of the invalid `androidx.room.util.copy` import in
  `SettingsViewModel`
- Safe malformed-JSON and failed-skill handling
- Shared, duplicate-free conversation history
- Typed input, generation/cancel indicators, and auto-scroll
- TTS integration and response-mode behavior
- Structured execution outcomes and sensitive-action confirmation
- Tests for prompt building, parsing, planning, and execution
- Persistent conversation and user-controlled long-term memory

The implementation should be extended from the existing components rather than
replacing the memory, task, or llama.cpp layers that are already in place.

## Privacy and security

- Prefer on-device inference.
- Do not log complete private prompts or conversations in production.
- Validate all model-generated JSON and action parameters.
- Execute only allowlisted capabilities.
- Never execute arbitrary shell commands or model-generated code.
- Require confirmation for sensitive or irreversible actions.
- Keep model files and settings under user-controlled app storage and
  SAF-selected locations.
- Gracefully handle missing, unreadable, corrupt, or unsupported models.

## Contributing

1. Work from the current source and the requirements document.
2. Preserve existing package names and public interfaces unless an intentional
   migration requires a change.
3. Keep changes focused and provide tests for behavior introduced or repaired.
4. Do not expose implemented capabilities before their skill exists and is
   validated.
5. Run the relevant unit tests and at least one debug app build before
   completing a change.