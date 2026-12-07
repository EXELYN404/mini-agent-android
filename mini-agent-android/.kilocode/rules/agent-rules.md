# Aturan Proyek Mini Agent Android (Kilo Code)

## Target Perangkat
- Target utama: HP Android kelas bawah dengan **RAM 2 GB**.
- DILARANG menambahkan UI berat (Compose, Navigation, dll.). Gunakan `TextView` / widget standar Android saja.
- Model AI **dibundle ke dalam APK** di `app/src/main/assets/model.litertlm` agar otomatis usable setelah install (tanpa perlu `adb push` model secara manual).
- Saat pertama kali dibuka, aplikasi menyalin model dari `assets` ke internal storage (`filesDir/model.litertlm`) secara otomatis.
- WAJIB selalu membersihkan memori via `agentEngine.release()` (memanggil `.close()` pada `Conversation` dan `Engine`) untuk menghindari memory leak. Panggil di `onDestroy()`.

## Backend & Konfigurasi Memori
- Gunakan `Backend.CPU` pada `EngineConfig` agar stabil di RAM 2 GB.
- Matikan thinking token via `ThinkingConfig(enableThinking = false)` untuk menghemat RAM.
- `android:largeHeap="true"` dan `ndk { abiFilters += listOf("arm64-v8a") }` agar ukuran APK lebih kecil.
- `aaptOptions { noCompress "litertlm" }` agar file model di assets tidak dikompress dan bisa dibaca langsung.

## Model yang Digunakan
- **FunctionGemma 270M** (`litert-community/functiongemma-mobile-actions_q8_ekv1024.litertlm`), quantized int8, ~272 MB.
- Khusus **agent / function-calling** (tool calling native).
- Lebih ramah RAM 2 GB dibanding Qwen3-0.6B (586 MB).

## Mode Offline (Tanpa ADB) — Default
- HP belum terhubung. JANGAN menjalankan perintah `adb` apa pun.
- Verifikasi perubahan hanya dengan:
  ```bash
  ./gradlew testDebugUnitTest assembleDebug
  ```
- Harapan akhir: `BUILD SUCCESSFUL` dan terbentuknya `app/build/outputs/apk/debug/app-debug.apk` dengan model ikut ter-bundle di dalam APK.

## Mode Pengujian Perangkat (Hanya jika diminta user)
- Install APK via:
  ```bash
  adb install -r app/build/outputs/apk/debug/app-debug.apk
  ```
- Model akan otomatis disalin ke internal storage saat pertama kali dibuka. Tidak perlu `adb push` model.
- Jalankan `MainActivity` dan pantau log:
  ```bash
  adb logcat -s MiniAgent:I AndroidRuntime:E
  ```

## Catatan API LiteRT-LM (litertlm-android 0.19.1)
- `AgentTools` implements `com.google.ai.edge.litertlm.ToolSet` dan terdaftar via `tool(AgentTools())`.
- `Engine(EngineConfig)` → `engine.initialize()` → `engine.createConversation(ConversationConfig)`.
- `conversation.sendMessage(prompt)` (sinkron) mengembalikan `Message`; gunakan `.toString()` untuk ambil teks.
- `ConversationConfig` menggunakan `systemInstruction = Contents.of("...")` dan `thinkingConfig = ThinkingConfig(enableThinking = false)`.
- Kotlin 2.3.20 (wajib >= 2.3 karena litertlm 0.19.1 bawa Kotlin metadata 2.4.0).