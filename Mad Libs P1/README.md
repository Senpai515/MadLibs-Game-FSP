# 📰 The Mad Libs Tribune 

!Java
!Spring Boot
!Stanford CoreNLP
!HTML5
!CSS3
!Vanilla JS

> An intelligent, full-stack, algorithmically generated word game. 
> Turn any paragraph into a fill-in-the-blank grammar puzzle instantly!

---

## 💡 Motivation
This project was built to explore Natural Language Processing (NLP) integration in web applications. By utilizing Stanford CoreNLP, the backend intelligently breaks down raw text, determines the part of speech for each word, and selectively redacts words to create a grammatically valid puzzle. It acts as both a fun game and an interactive English learning exercise!

## 🚀 Tech Stack
*   **Backend**: Java 17, Spring Boot, Stanford CoreNLP pipeline (Tokenization, Sentence Splitting, POS tagging).
*   **Frontend**: Vanilla HTML/JS, purely Custom CSS (No frameworks!), featuring a dynamic SVG noise texture and retro newspaper typewriter aesthetic.
*   **Architecture**: REST API architecture. Features complete frontend Offline-Fallback mechanisms via RegEx for uninterrupted demonstration capabilities.

## 🛠️ Setup Instructions

### 1. Backend Setup
Navigate to the `backend` directory. Ensure you have Java 17 and Maven installed.
```bash
cd backend
mvn clean install
mvn spring-boot:run
```
*Note: The first time running, Maven will download the Stanford CoreNLP models (approx. 500MB). When the application starts up, the NLP pipeline initializes which may take a few seconds.*
The server runs on `http://localhost:8080`.

### 2. Frontend Setup
Because the backend is configured with permissive CORS, you can simply open the `index.html` file directly in your browser:
```bash
cd frontend
# Double click index.html or open via terminal
open index.html
```
*(Alternatively, serve via Live Server in VS Code).*

## 🎮 How to Play
1.  **Submit**: Paste any paragraph of text (a story, a news snippet) into the redaction engine.
2.  **Parse**: The AI analyzes grammatical structures and hides select words.
3.  **Fill the Blanks**: Enter your own creative, absurd, or highly accurate words matching the requested Grammatical Categories (Nouns, Verbs, Adjectives).
4.  **Publish**: Reveal your distorted masterpiece side-by-side with the original text!

## 📸 Screenshots

*[ Placeholder for Screen 1: The Input Screen ]*

*[ Placeholder for Screen 2: Fill in the Blanks Screen ]*

*[ Placeholder for Screen 3: Results & Highlights ]*

## ✨ Features & Fallbacks
*   **Intelligent Scoring**: When you submit your completed story, the Spring Boot backend analyzes *your* inputs against the requested category (e.g., if it asked for a Noun, did you actually provide a Noun?) to generate a Grammar Score!
*   **Offline Mode**: If the Spring Boot backend is turned off, the vanilla JS frontend automatically intercepts network failures and falls back to a custom local Regex-based word parser, keeping the demo 100% playable for portfolio viewers!

## 🔮 Future Improvements
*   User Authentication to save favorite Mad Lib creations.
*   A Community Leaderboard for the funniest community submissions.
*   Difficulty toggles (e.g., Easy mode = Nouns only, Hard mode = Adverbs/Prepositions).
*   Multi-language support via alternative CoreNLP models (Spanish, French).

## 📜 License
This project is licensed under the MIT License.