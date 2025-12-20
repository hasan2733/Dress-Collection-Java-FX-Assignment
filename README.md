# Dress Collection Manager (JavaFX + MySQL)

This project is a **JavaFX application** designed to store and manage a dress collection.  
It was developed as part of an academic assignment to gain hands-on experience with **FXML**, **Java controllers**, and their collaboration with backend logic and databases.

---

## 🎯 Assignment Goals
- Learn how to design **JavaFX scenes** using FXML.
- Understand the **interaction between FXML and Java controllers**.
- Implement **data persistence** using text files and MySQL database.
- Practice **error handling**, **scene switching**, and **UI interactivity**.

---

## 🖼️ Application Overview
The application consists of **two main scenes**:

1. **Dress Entry Scene**
   - Enter dress details (name, size, price, quantity, discount code, etc.).
   - Each field has its own **error message** if validation fails.
   - Save button stores the data into a text file and MySQL database.
   - Automatically switches to the **Dress List Scene** after saving.

2. **Dress List Scene**
   - Displays all saved dresses in a **TableView**.
   - Shows the **last entered product by default**.
   - Clicking on a row displays the selected dress details.
   - Quantity less than 10 → text color turns **red**.
   - Discount code hidden by default → toggle button to show/hide.
   - Edit button → shows alert *“Feature coming soon”*.
   - Delete button → disabled.
   - Filter text field → search dresses by keyword (press Enter).

---

## ⚙️ Features
- **FXML-based UI** with controllers for each scene.
- **Validation messages** for each input field.
- **File persistence** (text file storage).
- **MySQL integration** for database storage.
- **Dynamic UI behavior**:
  - Conditional text coloring.
  - Toggle visibility for discount codes.
  - Scene switching with proper messages.

---

## 📂 Repository Contents
- `src/` → Java source files (controllers, models, main app).
- `resources/` → FXML files and UI assets.
- `Dress.java` → Model class for dress attributes.
- `DressController.java` → Controller for entry scene.
- `DressListController.java` → Controller for list scene.
- `README.md` → Project overview.
- `CONTRIBUTION.md` → Contribution guidelines.
- `images/` → Screenshots of the UI.

---

## 🖼️ Screenshots
![Dress Entry Scene](<img width="589" height="595" alt="image" src="https://github.com/user-attachments/assets/4646bcba-5eae-4278-ab6c-64f20ec425db" />
)  
![Dress List Scene](<img width="591" height="597" alt="image" src="https://github.com/user-attachments/assets/2413d261-d2d6-4a6a-8064-dea32d3acc64" />
)

---

## 🛠️ Technologies Used
- **JavaFX** (UI framework)
- **FXML** (scene design)
- **Java** (backend logic)
- **MySQL** (database integration)
- **Text File I/O** (basic persistence)

---

## 🚀 How to Run
1. Clone the repository:
   ```bash
   git clone https://github.com/your-username/dress-collection-javafx.git
