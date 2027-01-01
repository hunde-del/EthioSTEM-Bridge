EthioSTEM Bridge 🇪🇹🔬

AI-Powered Offline Bilingual STEM & Virtual Laboratory for Android



EthioSTEM Bridge is an offline-first Native Android application built to help Ethiopian secondary school students (Grades 7–12) overcome two major educational barriers: the sudden language transition from regional mother tongues (አማርኛ / Amharic and Afaan Oromoo) to English STEM instruction, and the lack of physical science laboratories in schools.

📥 Download & Install (100% Offline After Setup)

• Direct APK Download: Get EthioSTEM-Bridge-v1.0.0.apk from GitHub Releases.
• Telegram Distribution: Available directly on our Telegram channel (@EthioSTEMBridge) for zero-rated/Telegram package downloads.

Installation Steps on Android

1. Download EthioSTEM-Bridge-v1.0.0.apk onto your Android phone (Android 7.0 / API 24 or higher).
2. Tap the downloaded APK file and select Install (enable "Install from unknown sources" for your browser or Telegram if prompted).
3. Turn off mobile data or Wi-Fi and start using all features completely offline.

✨ Key Features

• 📖 Offline Bilingual STEM Reader:
	• Structured Physics, Biology, and Chemistry chapters loaded from external JSON curriculum packs (stem_curriculum.json).
	• Instant one-tap switching between አማርኛ (Amharic) and Afaan Oromoo explanations alongside English textbook text and key scientific glossaries.
• 🔬 Interactive Virtual Physics Lab:
	• Real-time Ohm's Law (V = I × R) circuit simulation built with Jetpack Compose Canvas.
	• Interactive Voltage and Resistance sliders with live electron flow animation, dynamic bulb brightness, power calculations, and bilingual physics breakdowns.
• 📷 HD Offline Camera Textbook Scanner (ML Kit OCR):
	• Uses high-resolution camera capture (FileProvider) and Google ML Kit Text Recognition to scan printed English science pages offline with >90% accuracy.
• 🧠 RAM-Aware Hybrid AI Engine:
	• Detects device RAM at runtime (DeviceCapabilityHelper) to prevent out-of-memory crashes on budget 2GB–4GB student phones while unlocking Google MediaPipe Tasks GenAI (.task Gemma LLM inference) on 6GB+ RAM devices.

🛠️ Tech Stack & Project Structure

• Language & UI: Kotlin, Jetpack Compose, Material Design 3
• On-Device AI & Vision: Google ML Kit Text Recognition (16.0.1), Google MediaPipe Tasks GenAI (0.10.22)
• Data & Serialization: Gson (2.11.0) with external JSON curriculum assets
Show Code
Download diagram SVG

🚀 Building from Source (For Contributors)

1. Clone the repository:bash
git clone https://github.com/hunde-del/EthioSTEM-Bridge.git
Use code with caution.
2. Open the project in Android Studio (JDK 17, Min SDK 24, Target SDK 35).
3. Allow Gradle Sync to download dependencies and press Run (Shift + F10) on a physical Android device or emulator.
4. (See docs/PROJECT_PLAN.md for the full Product Requirements Document and multi-phase roadmap).
