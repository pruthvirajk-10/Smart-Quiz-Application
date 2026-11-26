# Smart Quiz Application — Java Swing

## Overview
A desktop multiple-choice quiz application built with Java Swing and OOP. Students enter their name and roll number, answer 10 Java/OOP questions, and receive an automatically calculated result. Results are appended to a text file.

## Requirements
- Windows 10/11
- JDK 8 or later (JDK 27 supported)
- VS Code recommended
- No database or external libraries

## Features
- Welcome screen and instructions
- Student name/roll number validation
- 10 MCQs with four radio-button options
- Previous/Next navigation; selected answers are retained
- Five-minute countdown and automatic submission on timeout
- Submit confirmation and unanswered count
- Automatic score, percentage and pass status (4/10)
- Restart and return-home controls
- Persistent result records in `results/quiz_results.txt`

## Folder structure
```text
Smart_Quiz_Application/
├── src/SmartQuizApplication.java
├── Output_PDF/Smart_Quiz_Output.pdf
├── Smart_Quiz_Output.pdf
├── README.md
├── RUN_PROJECT.bat
└── .gitignore
```
The `results` directory is created automatically after the first submission.

## Run in VS Code (Windows)
1. Extract the ZIP.
2. Open this folder in VS Code.
3. Select Terminal → New Terminal.
4. Check installation: `java --version` and `javac --version`.
5. Compile:
   `javac -encoding UTF-8 -d out src\SmartQuizApplication.java`
6. Run:
   `java -cp out SmartQuizApplication`

Or double-click `RUN_PROJECT.bat` if the JDK `bin` directory is on PATH.

## OOP concepts
- **Class and Object:** Student, Question, Quiz, QuizResult, ResultSaver and SmartQuizApplication.
- **Encapsulation:** Model data is private and accessed through methods.
- **Inheritance:** SmartQuizApplication extends JFrame.
- **Abstraction:** Separate classes manage student data, questions, quiz logic and result saving.
- **Polymorphism:** Swing listener callbacks implement framework event-handler contracts; the app can be extended with custom screen classes.

## Quiz configuration
10 questions; 1 mark each; maximum 10; no negative marking; 5-minute timer; pass score 4/10; topic Java and OOP.

## Result storage
Each submitted attempt is appended to `results/quiz_results.txt` with date/time, student details, attempted count, score, percentage and status.

## Important
- Do not rename `SmartQuizApplication.java` unless you also rename its public class.
- Keep the source file in the `src` folder.
- The accompanying output PDF contains representative screen illustrations and sample result data, not captured live screenshots. If actual execution screenshots are specifically required, run the app and capture each screen using Windows Snipping Tool (`Win + Shift + S`).
