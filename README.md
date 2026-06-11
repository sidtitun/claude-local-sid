# InterviewAce

An Android app for realistic mock-interview practice powered by Claude. You talk (or type)
to an AI interviewer that asks role-specific questions, probes your answers with realistic
follow-ups, and ends every session with a structured, content-level feedback report.

## Why this app — market research

A review of the leading AI interview-prep tools in 2026 surfaced consistent gaps that
InterviewAce is designed to close:

| Existing tool | Strength | Demerit | How InterviewAce solves it |
|---|---|---|---|
| Google Interview Warmup | Free, good warmup | Not built around your job description, resume, or target company; only basic phrasing insights | Setup screen takes target role, experience level, and a pasted job description; every question is grounded in them |
| Yoodli | Best-in-class delivery coaching (pace, fillers) | Doesn't evaluate the *substance* of answers; technical and case interviews aren't its target | Claude evaluates content: STAR structure, technical correctness, specificity, impact — with model answers for weak responses |
| Final Round AI | Realistic avatars, 4.9/5 rated | Most expensive in the category (~$148/month) | Bring-your-own-API-key: a full mock interview costs cents, no subscription |
| Pramp / peer platforms | Real humans | Scheduling friction, daily limits, inconsistent partner quality | Available 24/7 on your phone, unlimited sessions |
| Most chat-based tools | Easy to use | Scripted question lists, no adaptive follow-ups | True multi-turn conversation — the interviewer digs into your previous answer the way a real one does |

## Features

- **Four interview modes** — Behavioral (STAR), Technical, System Design, HR screen
- **Personalized questions** — grounded in your role, level, and pasted job description
- **Streaming conversation** — interviewer replies render token-by-token over SSE
- **Adaptive follow-ups** — the interviewer probes shallow answers before moving on
- **Voice or text answers** — built-in Android speech recognition for spoken practice
- **Structured feedback report** — overall score, per-question review with model answer
  outlines, content feedback, and the top 3 things to practice

## Architecture

- **Kotlin + Jetpack Compose** (Material 3), single-activity, MVVM
- **Official Anthropic Java SDK** (`com.anthropic:anthropic-java`) — Kotlin uses the Java SDK
- **Model:** `claude-opus-4-8` with adaptive thinking, streamed via `createStreaming()` (SSE)
- **Multi-turn handling:** the Messages API is stateless, so `ClaudeInterviewer` keeps the
  full `MessageParam` history and resends it each turn; the streamed reply is appended back
  as the assistant turn
- **System prompts:** built per session in `InterviewPrompts` from the interview config

```
ui/ (Compose screens)  →  InterviewViewModel (StateFlow)  →  ClaudeInterviewer (Anthropic SDK)
                                                          →  ApiKeyStore (EncryptedSharedPreferences)
```

## API key handling

This is a **BYOK (bring your own key)** app:

- The key is entered once and stored in `EncryptedSharedPreferences` (AES-256-GCM, master
  key in the Android Keystore). It never leaves the device except over TLS directly to
  `api.anthropic.com`.
- **Do not ship a hardcoded API key in any APK** — anything bundled in an app can be
  extracted. For a public-store release, replace the BYOK flow with a small backend proxy
  that holds the key server-side and enforces per-user quotas.

## Building

Open the project in Android Studio (Ladybug or newer) and run the `app` configuration, or:

```sh
./gradlew :app:assembleDebug
```

Requires JDK 17 and the Android SDK (compileSdk 35, minSdk 26).

## Research sources

- [Best AI Mock Interview Platforms 2026 Compared — Revarta](https://www.revarta.com/blog/best-ai-mock-interview-platforms-2026)
- [Best AI for Interview Preparation 2026: 10 Tested — Interview Sidekick](https://interviewsidekick.com/blog/ai-interview-prep-tools)
- [Best AI Mock Interview Tools in 2026 — Interview Sidekick](https://interviewsidekick.com/blog/ai-mock-interview-tools)
- [7 Best AI Interview Prep Tools for Job Seekers in 2026](https://brianvanderwaal.com/best-ai-interview-prep-tools/)
- [Best AI Interview Practice Tools in 2026 — Himalayas](https://himalayas.app/advice/best-ai-interview-practice-tools)
- [Yoodli Review 2026: AI Interview Coach Tested (Pros & Cons)](https://resumehog.com/blog/posts/yoodli-review-2026-is-this-ai-interview-coach-worth-it.html)
- [Best AI Mock Interview Tools for Jobseekers in 2026 — Articuler](https://www.articuler.ai/resources/compare/best-ai-mock-interview-tools/)
- [Yoodli Alternative — AceRound Blog](https://www.aceround.app/blog/yoodli-alternative/)
- [8 Best Free AI Interview Tools (2026 Hands-On Picks)](https://www.linkjob.ai/interview-questions/free-ai-interview-assistant/)
- [Best AI Mock Interview Tools 2026: 7 Platforms Compared — OphyAI](https://ophyai.com/best-ai-mock-interview)
