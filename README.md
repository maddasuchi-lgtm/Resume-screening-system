# AI-Based Resume Screening System

An **AI-Based Resume Screening System** built using **Java Swing** that automates the process of screening resumes by comparing candidate skills with a job description. The application extracts keywords from resumes, calculates a match score, ranks candidates, and provides hiring recommendations through an easy-to-use desktop interface.

---

## 📌 Features

- Create and update job profiles
- Upload multiple resumes (`.txt` and `.docx`)
- Extract text from uploaded resumes
- Keyword extraction using text processing
- Resume-job matching algorithm
- Match score calculation
- Candidate ranking based on score
- Hiring recommendations:
  - ✅ Shortlisted
  - ⚠️ Review Manually
  - ❌ Rejected
- User-friendly Java Swing GUI
- Load demo data for testing

---

## 🛠️ Technologies Used

- Java
- Java Swing
- Java Collections Framework
- File Handling
- Text Processing
- ZIP Input Stream (for `.docx` parsing)

---

## 📂 Project Structure

```
ResumeScreeningApp.java
│
├── ResumeScreeningApp (Main GUI)
├── Candidate
├── JobDescription
└── ScreeningEngine
```

---

## 🚀 How It Works

1. Launch the application.
2. Click **Set Job Profile** and enter the job title and required skills.
3. Upload one or more resumes (`.txt` or `.docx`).
4. Click **Screen Resumes** to compare resumes with the job description.
5. View ranked candidates with:
   - Match Score
   - Matched Skills
   - Hiring Recommendation

---

## 📊 Screening Process

The application:

- Extracts keywords from the job description.
- Extracts keywords from each uploaded resume.
- Removes common stop words.
- Matches resume keywords against job requirements.
- Calculates the match percentage using:

```
Match Score = (Matched Keywords / Job Keywords) × 100
```

Candidates are then ranked based on their scores.

---

## 📋 Recommendation Criteria

| Match Score | Recommendation |
|-------------|---------------|
| 50% and above | Shortlisted |
| 20% – 49% | Review Manually |
| Below 20% | Rejected |

---

## 📁 Supported File Formats

- `.txt`
- `.docx`

---

## ▶️ Running the Project

### Prerequisites

- Java JDK 8 or later

### Compile

```bash
javac ResumeScreeningApp.java
```

### Run

```bash
java ResumeScreeningApp
```

---

## 💡 Future Enhancements

- PDF resume support
- Natural Language Processing (NLP) for better matching
- Database integration
- User authentication
- Export screening results to Excel/PDF
- Machine Learning-based resume ranking

---

## 📸 Application Workflow

```
Set Job Profile
        │
        ▼
Upload Resumes
        │
        ▼
Extract Resume Text
        │
        ▼
Keyword Extraction
        │
        ▼
Match Skills
        │
        ▼
Calculate Score
        │
        ▼
Rank Candidates
        │
        ▼
View Results
```

---

## 👨‍💻 Author

**Suchithra**

Computer Science Engineering Student

---

## 📄 License

This project is developed for educational and learning purposes.
