# LearningAssistant — AI-Powered SEAL Exam Prep App

![Android](https://img.shields.io/badge/Platform-Android-green)
![Java](https://img.shields.io/badge/Language-Java-orange)
![API](https://img.shields.io/badge/LLM-Groq%20LLaMA%203.3-blue)
![Min SDK](https://img.shields.io/badge/Min%20SDK-24-yellow)
![Deakin](https://img.shields.io/badge/Unit-SIT708-red)

An Android learning assistant app built for **SIT708 Task 6.1D and Task 10.1D** at Deakin University. The app helps Victorian Year 6 students prepare for the **SEAL (Select Entry Accelerated Learning)** exam using AI-powered quizzes, hints, answer explanations, flashcard generation and personalised learning summaries powered by the **Groq API (LLaMA 3.3 70B)**.

---

## Table of Contents

- [Overview](#overview)
- [New in Task 10.1D](#new-in-task-101d)
- [All Screens](#all-screens)
- [LLM Integration](#llm-integration)
- [Tech Stack](#tech-stack)
- [Project Structure](#project-structure)
- [Setup Instructions](#setup-instructions)
- [How to Run](#how-to-run)
- [LLM Declaration](#llm-declaration)

---

## Overview

LearningAssistant is a personalised learning platform for Year 6 students preparing for Victoria's SEAL entry exam. Students register an account, select their areas of interest, and receive AI-powered quizzes, hints, answer explanations and flashcards tailored to SEAL exam topics including Mathematics, Reasoning, English and more.

---

## New in Task 10.1D

Three new screens and three new features were added in Task 10.1D:

### Profile Screen
- Displays username, email and aggregated performance statistics
- Total questions attempted, correctly answered and incorrect answers
- AI-powered learning summary — personalised improvement suggestions from Groq API
- Share button — Android native share sheet with stats as text

### History Screen
- Lists all past quiz attempts from the Room database
- Colour-coded score badges — green for 80%+, blue for 60-79%, red below 60%
- Expandable accordion items showing correct, incorrect and percentage breakdown

### Upgrade Account Screen
- Three subscription tiers: Starter ($4.99), Intermediate ($9.99, Best Seller), Advanced ($14.99)
- Purchase button opens a bottom sheet with simulated Google Pay and card payment UI
- On confirmation, plan is saved and button updates to show current plan

---

## All Screens

| Screen | Description | Task |
|--------|-------------|------|
| Login | Username and password login | 6.1D |
| Register | Full registration with email, password and phone | 6.1D |
| Interests | Topic chip selection — up to 10 SEAL exam topics | 6.1D |
| Dashboard | Home screen with task cards and bottom navigation | 6.1D |
| Quiz | Multiple choice quiz with AI hint per question | 6.1D |
| Results | Per-question results with AI explanation for wrong answers | 6.1D |
| Flashcards | Topic selector with AI-generated 3-card flashcard sets | 6.1D |
| Profile | Stats dashboard with AI summary and share feature | 10.1D |
| History | Past quiz history with expandable details | 10.1D |
| Upgrade | Subscription tiers with simulated payment flow | 10.1D |

---

## LLM Integration

The app uses the **Groq API** with the **LLaMA 3.3 70B Versatile** model. All LLM calls are made directly from Android using Retrofit.

### Feature 1 — Generate Hint (Quiz Screen)
Tapping Get Hint constructs a context-aware prompt, shows it in the UI, displays a loading spinner and returns a hint without revealing the answer.

### Feature 2 — Explain Answer (Results Screen)
Triggered automatically for each incorrect answer. Shows prompt, loading state and AI explanation per question card.

### Feature 3 — Generate Flashcards (Flashcards Screen)
Generates 3 structured Q&A flashcards for a selected topic, parsed and rendered as card views.

### Feature 4 — AI Learning Summary (Profile Screen)
Sends performance statistics to the API and returns a personalised summary of weak areas and improvement suggestions.

---

## Tech Stack

| Component | Technology |
|-----------|------------|
| Language | Java |
| Min SDK | API 24 — Android 7.0 |
| Target SDK | API 36 |
| Database | Room (SQLite) |
| HTTP Client | Retrofit 2 + OkHttp |
| LLM API | Groq API — LLaMA 3.3 70B Versatile |
| UI Components | Material Design Components |
| Animations | Android AnimationUtils |
| Session Storage | SharedPreferences |
| Payment UI | BottomSheetDialog (simulated) |

---

## Project Structure

```
com.keerthana.learningassistant
├── LoginActivity.java
├── api/
│   ├── LLMApiService.java
│   ├── LLMClient.java
│   ├── LLMHelper.java
│   ├── LLMRequest.java
│   └── LLMResponse.java
├── database/
│   ├── AppDatabase.java
│   ├── UserDao.java
│   └── QuizResultDao.java
├── model/
│   ├── User.java
│   ├── QuizResult.java
│   └── Question.java
├── ui/
│   ├── auth/
│   │   ├── RegisterActivity.java
│   │   └── InterestsActivity.java
│   ├── dashboard/
│   │   └── DashboardActivity.java
│   ├── quiz/
│   │   ├── QuizActivity.java
│   │   └── ResultsActivity.java
│   ├── flashcards/
│   │   └── FlashcardsActivity.java
│   ├── profile/
│   │   └── ProfileActivity.java
│   ├── history/
│   │   └── HistoryActivity.java
│   └── upgrade/
│       └── UpgradeActivity.java
└── utils/
    └── QuizData.java
```

---

## Setup Instructions

### Prerequisites
- Android Studio Meerkat 2025 or later
- Android device or emulator running API 24 or higher
- Free Groq API key from [console.groq.com](https://console.groq.com)

### Step 1 — Clone the repository
```bash
git clone https://github.com/YOUR_USERNAME/LearningAssistant.git
cd LearningAssistant
```

### Step 2 — Add your Groq API key
Open `app/src/main/res/values/strings.xml` and replace:
```xml
<string name="groq_api_key">ADD_YOUR_GROQ_API_KEY_HERE</string>
```

### Step 3 — Sync and build
Open in Android Studio, click **Sync Now**, then **Build → Make Project**.

### Step 4 — Run
Connect your Android device or start an emulator and click **Run**.

---

## How to Run

1. Launch the app — Login screen appears
2. Tap **Need an Account?** to register
3. Fill in details and tap **Create new Account**
4. Select your interests and tap **Next**
5. You land on the Dashboard
6. Tap **Start Quiz** for a Mathematics or Reasoning quiz
7. Tap **Get Hint** on any question for an AI hint
8. Submit to see results with AI explanations for wrong answers
9. Tap **Cards** in the bottom nav for flashcard generation
10. Tap **Profile** to see stats and get an AI learning summary
11. Tap **History** to see past quiz attempts
12. Tap **Upgrade** to see subscription tiers and simulate a purchase
13. Tap **Logout** to log out

---

## API Reference

- **Provider:** Groq (console.groq.com)
- **Base URL:** `https://api.groq.com/`
- **Endpoint:** `openai/v1/chat/completions`
- **Model:** `llama-3.3-70b-versatile`
- **Free tier:** 30 requests per minute, 14,400 per day

---
