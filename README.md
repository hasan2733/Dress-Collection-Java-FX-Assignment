<div align="center">

![Dress Collection Manager](docs/banner.svg)

# 👗 Dress Collection Manager

**A JavaFX desktop app to add, search and manage a dress collection — with FXML scenes, text-file persistence and optional MySQL storage.**

[![Java](https://img.shields.io/badge/Java-17-ED8B00?logo=openjdk&logoColor=white)](https://openjdk.org/)
[![JavaFX](https://img.shields.io/badge/JavaFX-17.0.6-2563EB)](https://openjfx.io/)
[![MySQL](https://img.shields.io/badge/MySQL-8-4479A1?logo=mysql&logoColor=white)](https://www.mysql.com/)
[![Maven](https://img.shields.io/badge/Maven-build-C71A36?logo=apachemaven&logoColor=white)](https://maven.apache.org/)
[![Build](https://github.com/hasan2733/Dress-Collection-Java-FX-Assignment/actions/workflows/build.yml/badge.svg)](https://github.com/hasan2733/Dress-Collection-Java-FX-Assignment/actions/workflows/build.yml)

[Download](#-download) · [Features](#-features) · [Run from source](#-run-from-source) · [MySQL setup](#-mysql-setup-optional) · [How it works](#-how-it-works)

</div>

![AI-generated illustration of the app (not a real screenshot)](images/ai-generated-dress-collection-illustration.svg)

> 🖼️ The picture above is an **AI-generated illustration**, not a real screenshot.

---

## 🎯 About

Built for the **Programming Language II** course at Southeast University to learn how **FXML scenes**, **Java controllers**, **file I/O** and a **MySQL database** work together in one real desktop application. The original assignment behaviour is preserved — two scenes, per-field validation, masked discount codes, low-stock highlighting — and polished into a clean, runnable project.

## ✨ Features

### 📝 Dress Entry scene
- Name, type (Hoodie / Sweater / Cap / Shirt / Pant / Shari), size, colour, price slider (**500–5000 BDT** with live value), details (max 50 characters), purchase date, quantity (**0–500**), unique discount code, targeted customer, Facebook-boosting toggle and a picture upload with preview.
- **Per-field error messages** — every invalid field explains itself; errors clear on the next save attempt.
- Validation: colour must be **black or white**, purchase date cannot be in the future, discount code must be **unique** across the file and the database.

### 📋 Dress List scene
- Table of all dresses; the **last entered product is shown by default**, clicking any row shows its details.
- **Live search** as you type (name, type, colour, size, customer, details).
- Discount code stays **masked (`*********`)** until you press **Show**.
- Quantity **below 10 turns red** (low-stock warning).
- **Delete** removes the selected dress after confirmation (file + database).
- Live stats bar: total stock, hoodie count/average price, items above 1000 BDT, low-stock count — computed with Java Streams.

### 💾 Persistence, two ways
- Always appends to **`dress.txt`** (one comma-separated dress per line).
- Also inserts into **MySQL** when credentials are configured — and the list scene reads from MySQL when it has rows, otherwise from the file.
- **No MySQL? No problem.** Without `DB_PASSWORD` the app runs fully in file-only mode, so it demos anywhere.

## ⬇️ Download

Grab the latest build from [**Releases**](https://github.com/hasan2733/Dress-Collection-Java-FX-Assignment/releases) — unzip `dress-collection-linux.zip` and run:

```bash
./dress-collection/bin/app
```

No separate Java install needed (the zip bundles its own runtime and the sample `dress.txt`). Linux build; on Windows/macOS run from source below.

## 🚀 Run from source

Requires **JDK 17+**. Maven is bundled via the wrapper.

```bash
git clone https://github.com/hasan2733/Dress-Collection-Java-FX-Assignment.git
cd Dress-Collection-Java-FX-Assignment
./mvnw javafx:run        # Windows: mvnw.cmd javafx:run
./mvnw test              # run the unit tests
```

## 🗄️ MySQL setup (optional)

```bash
mysql -u root -p < database/schema.sql
```

Then provide credentials through **environment variables** — never hard-code a password:

```bash
export DB_URL="jdbc:mysql://localhost:3306/dressdb"
export DB_USER="root"
export DB_PASSWORD="your-mysql-password"
./mvnw javafx:run
```

See [`.env.example`](.env.example). The schema creates database `dressdb` and table `dress` with a unique discount code and price/quantity checks.

## 🧭 How it works

```mermaid
flowchart LR
    A[Form scene<br/>form.fxml + FormController] -->|valid dress| B[dress.txt]
    A -->|if DB configured| C[(MySQL dressdb)]
    A -->|Save / Show List| D[List scene<br/>list.fxml + ListController]
    C -->|rows exist| D
    B -->|fallback| D
    D -->|Back| A
```

| Piece | Role |
|---|---|
| `HelloApplication` | Entry point, window + scene switching, loads `app.css` |
| `FormController` / `form.fxml` | Entry form, validation, save to file + DB |
| `ListController` / `list.fxml` | Table, live search, details, masked code, delete, stream stats |
| `Dress` | Model for one collection record |
| `DressFileStore` | `dress.txt` parse / format / append / delete (unit-tested) |
| `ConnectionSingleton` | Lazy MySQL connection from environment variables |
| `app.css` | Plum / rose / cream theme for both scenes |

## 📂 Project structure

```text
├── database/schema.sql                  # MySQL schema (dressdb.dress)
├── docs/banner.svg                      # README banner
├── images/                              # AI-generated illustration (labelled)
├── dress.txt                            # Sample data / file persistence
├── pom.xml                              # Maven build (Java 17, JavaFX, MySQL, JUnit)
└── src/
    ├── main/java/bd/edu/seu/dress_collection/
    │   ├── HelloApplication.java
    │   ├── FormController.java
    │   ├── ListController.java
    │   ├── Dress.java
    │   ├── DressFileStore.java
    │   ├── ConnectionSingleton.java
    │   └── Drs.java
    ├── main/resources/bd/edu/seu/dress_collection/
    │   ├── form.fxml
    │   ├── list.fxml
    │   └── app.css
    └── test/java/bd/edu/seu/dress_collection/
        └── DressFileStoreTest.java
```

## 🛠️ Technologies

Java 17 · JavaFX 17 (FXML + CSS) · MySQL Connector/J · Maven · JUnit 5 · GitHub Actions (build, test, downloadable jlink release)

## 🤝 Contributing

Issues and pull requests are welcome — see [CONTRIBUTING.md](CONTRIBUTING.md).

## 👤 Author

**Abid Hasan** — CSE, Southeast University
[Portfolio](https://abidhasan27.me) · [GitHub](https://github.com/hasan2733) · [LinkedIn](https://www.linkedin.com/in/abid-hasan-592083282)
