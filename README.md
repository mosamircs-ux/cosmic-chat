# 🚀 Cosmic Chat

**Cosmic Chat** is a modern, space-themed secure multi-agent messaging terminal built with Android Jetpack Compose and powered by the Gemini API. Designed for interstellar team collaboration, real-time AI assistance, and galaxy story sharing, Cosmic Chat offers a futuristic communication experience across deep space.

---

## 📽️ Video Overview

<video src="screenshots/SVID_20260629_074525_1.mp4" width="100%" controls title="Cosmic Chat Demo"></video>

*Direct link to video: [Watch App Walkthrough](screenshots/SVID_20260629_074525_1.mp4)*

---

## ✨ Features & Visual Tour

### 📊 Project Dashboard & Telemetry
Keep track of mission milestones, project launch readiness, open tasks, active crew collaborators, and system health metrics at a glance.

![Dashboard Overview](screenshots/Screenshot_20260629_084307_com_aistudio_cosmicmessenger_zrpvqm_MainActivity.jpg)

---

### 💬 Active Channels & Transmission Dialogs
Engage in seamless point-to-point communication with cosmic crew members, AI assistants (Nebula AI), and multi-agent Kepler group transmission channels.

| Active Channels Feed | Launch Channel Modal |
| :---: | :---: |
| ![Active Channels](screenshots/Screenshot_20260629_084309_com_aistudio_cosmicmessenger_zrpvqm_MainActivity.jpg) | ![Transmission Channel Dialog](screenshots/Screenshot_20260629_084315_com_aistudio_cosmicmessenger_zrpvqm_MainActivity.jpg) |

---

### 🌌 Galaxy Stories & Chronicles Feed
Share ephemeral cosmic updates and photo memories with custom deep-space background themes (Earth, Nebula, Starfield). Explore crew posts in the live Chronicles Feed.

| Chronicles & Stories Feed | Create Ephemeral Story | Story Detail View |
| :---: | :---: | :---: |
| ![Galaxy Stories Feed](screenshots/Screenshot_20260629_084318_com_aistudio_cosmicmessenger_zrpvqm_MainActivity.jpg) | ![Log Story Modal](screenshots/Screenshot_20260629_084321_com_aistudio_cosmicmessenger_zrpvqm_MainActivity.jpg) | ![View Story Dialog](screenshots/Screenshot_20260629_084326_com_aistudio_cosmicmessenger_zrpvqm_MainActivity.jpg) |

---

### 📡 Uplink Signals & Security Quarantine Vault
Manage incoming contact transmission requests and isolate unauthorized transmission attempts in the high-security quarantine vault with dynamic contact unlinking.

| Incoming Signals & Uplinks | Security & Quarantine Vault |
| :---: | :---: |
| ![Uplink Signals](screenshots/Screenshot_20260629_084330_com_aistudio_cosmicmessenger_zrpvqm_MainActivity.jpg) | ![Security Vault](screenshots/Screenshot_20260629_084332_com_aistudio_cosmicmessenger_zrpvqm_MainActivity.jpg) |

---

### 👨‍🚀 Hot-Swap Sessions & Profile Registration
Switch effortlessly between active crew member sessions (e.g., Luna Star, Astro Dave, Nebula AI, Commander Sol, Zorblax Prime) or register new uplink profiles on the fly.

![Hot-Swap Active Sessions](screenshots/Screenshot_20260629_084336_com_aistudio_cosmicmessenger_zrpvqm_MainActivity.jpg)

---

## ⚙️ Run Locally

**Prerequisites:**  [Android Studio](https://developer.android.com/studio)


1. Open Android Studio
2. Select **Open** and choose the directory containing this project
3. Allow Android Studio to fix any incompatibilities as it imports the project.
4. Create a file named `.env` in the project directory and set `GEMINI_API_KEY` in that file to your Gemini API key (see `.env.example` for an example)
5. Remove this line from the app's `build.gradle.kts` file: `signingConfig = signingConfigs.getByName("debugConfig")`
6. Run the app on an emulator or physical device

