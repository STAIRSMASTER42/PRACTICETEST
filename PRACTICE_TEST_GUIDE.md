# Practice Test File Guide

This guide explains how to create and edit practice test files for Practice Tester.

---

## File locations

| File | Purpose |
|------|--------|
| **`src/main/resources/data/questions.txt`** | Main question bank. Loaded when you choose **Start Quiz**. Edit this file to add or change questions. |
| **`~/.practice-tester/review_questions.txt`** | Review list. Created automatically when you mark questions for review. You can also edit this file by hand; it uses the same format. |

---

## Format overview

- **Questions are separated by one or more blank lines.** Each block of non-blank lines is one question.
- **Each question is a set of key–value pairs.** A key is a word at the start of a line followed by a colon (`:`). The value is the rest of that line and can continue on the next lines until the next key.
- **Line order doesn’t matter** within a block, but keeping a consistent order (e.g. ID → TYPE → PROMPT → CHOICES → ANSWER → EXPLANATION → TAGS) makes files easier to read and edit.

---

## Required fields

Every question block must include:

| Key | Description |
|-----|-------------|
| **ID** | Unique identifier for the question (e.g. `q1`, `capital-france`). Used for deduplication in the review file. |
| **TYPE** | One of: **MC**, **TF**, **SALL** (see question types below). |
| **PROMPT** | The question text. Can span multiple lines. |
| **ANSWER** | The correct answer. Format depends on TYPE (see below). |
| **CHOICES** | Required for **MC** and **SALL**. Optional for **TF** (see True/False). |

---

## Question types

### MC (Multiple choice – single answer)

- **CHOICES:** List options as `A)`, `B)`, `C)`, etc. One option per line.
- **ANSWER:** Exactly one letter, e.g. `B`.

Example:

```
ID: q1
TYPE: MC
PROMPT: What is the capital of France?
CHOICES:
A) London
B) Paris
C) Berlin
D) Madrid
ANSWER: B
```

### TF (True/False)

- **CHOICES:** Optional. If you omit CHOICES, the app uses **A) TRUE** and **B) FALSE** automatically.
- **ANSWER:** Either `TRUE` or `FALSE` (case-insensitive).

Example (no CHOICES):

```
ID: q2
TYPE: TF
PROMPT: The keyword used to define a class in Java is "class".
ANSWER: TRUE
```

Example (with CHOICES, if you want custom labels):

```
ID: q2b
TYPE: TF
PROMPT: The Earth is flat.
CHOICES:
A) TRUE
B) FALSE
ANSWER: FALSE
```

### SALL (Select all that apply)

- **CHOICES:** Same style as MC: `A)`, `B)`, `C)`, etc.
- **ANSWER:** Comma-separated letters for all correct options, e.g. `A,C,E`. Order doesn’t matter.

Example:

```
ID: q3
TYPE: SALL
PROMPT: Which of the following are primitive types in Java? (Select all that apply.)
CHOICES:
A) int
B) String
C) boolean
D) Integer
E) double
ANSWER: A,C,E
```

---

## Optional fields

| Key | Description |
|-----|-------------|
| **EXPLANATION** | Shown after the user submits an answer. Can be multiple lines. Omit or leave blank to show nothing. |
| **TAGS** | Comma- or semicolon-separated tags (e.g. `java, types`). Used by the **Tag filter** on the start screen. |

Example with optional fields:

```
ID: q1
TYPE: MC
PROMPT: What is the capital of France?
CHOICES:
A) London
B) Paris
C) Berlin
D) Madrid
ANSWER: B
EXPLANATION: Paris is the capital and largest city of France.
TAGS: geography, europe
```

---

## Rules and tips

1. **IDs must be unique** within a file. Duplicate IDs in the review file are skipped when appending.
2. **Choice labels** are single letters (A, B, C, …). The text after `)` is the option text.
3. **ANSWER** for MC/SALL must use letters that appear in CHOICES. For TF, use exactly `TRUE` or `FALSE` if you omit CHOICES.
4. **Blank lines** separate questions. Don’t use a blank line in the middle of a value if you want it to stay one block.
5. **Encoding:** Save files as **UTF-8** so special characters and accents display correctly.
6. **Tag filter:** On the start screen, “All” shows every question; choosing a tag shows only questions that have that tag in TAGS.

---

## Minimal examples

**Shortest MC:**

```
ID: tiny-mc
TYPE: MC
PROMPT: What is 2 + 2?
CHOICES:
A) 3
B) 4
ANSWER: B
```

**Shortest TF (no CHOICES):**

```
ID: tiny-tf
TYPE: TF
PROMPT: The sky is blue.
ANSWER: TRUE
```

**Shortest SALL:**

```
ID: tiny-sall
TYPE: SALL
PROMPT: Pick the vowels.
CHOICES:
A) A
B) B
C) E
ANSWER: A,C
```

---

## Where to put your file

- **Main bank:** Replace or edit `src/main/resources/data/questions.txt`, then run the app. **Start Quiz** loads this file.
- **Review file:** Questions you mark for review are appended to `~/.practice-tester/review_questions.txt`. You can also paste blocks into that file by hand; **Start Review Quiz** loads it. Duplicate IDs are not added again.

For more sample questions, see `src/main/resources/data/questions.txt` in this project.
