# Nishan Supermarket – Phase 3 Setup Guide
## COMP333 | Birzeit University

---

## 📁 Project Structure

```
nishan_project/
├── src/
│   └── supermarket/
│       ├── Main.java          ← Launch point
│       ├── Dashboard.java     ← Navbar + Home/Blog/Info pages
│       ├── DBConnection.java  ← MySQL connection
│       ├── Product.java       ← Product model
│       ├── ProductDAO.java    ← CRUD queries
│       └── ProductPage.java   ← Product management UI
├── images/
│   ├── home_store.jpg         ← Home page hero photo
│   ├── bakery.jpg             ← Bakery card photo
│   ├── supermarket.jpg        ← Supermarket card photo
│   ├── inventory.jpg          ← Inventory card photo
│   ├── sales.jpg              ← Sales card photo
│   └── info_logo.jpg          ← Info page logo
└── nishan_schema.sql          ← Full MySQL database setup
```

---

## ⚙️ Step 1 – Set Up the Database

1. Open **MySQL Workbench** (or any MySQL client)
2. Run the file `nishan_schema.sql`:
   ```sql
   SOURCE /path/to/nishan_schema.sql;
   ```
   Or open it in Workbench and click ⚡ Execute
3. This creates the `nishan_supermarket` database with all tables and sample data

**Your DB credentials in DBConnection.java:**
```
URL:      jdbc:mysql://localhost:3306/nishan_supermarket
User:     root123
Password: root123
```
Change these if your MySQL credentials are different.

---

## 🖥️ Step 2 – Set Up Eclipse Project

1. Open **Eclipse IDE**
2. **File → New → Java Project** → Name it `NishanSupermarket`
3. Copy all `.java` files from `src/supermarket/` into your project's `src/supermarket/` package
4. **Add Libraries:**
   - Right-click project → **Build Path → Add External JARs**
   - Add `javafx-sdk/lib/*.jar` (all JavaFX jars)
   - Add `mysql-connector-java-x.x.x.jar`

---

## 🖼️ Step 3 – Add Images

**Option A (Recommended – run from Eclipse):**
- Place the `images/` folder in the **root of your Eclipse project**
  (same level as `src/`)
- The app will find them automatically

**Option B (run as JAR):**
- Place the `images/` folder next to your `.jar` file

---

## ▶️ Step 4 – Run the Project

1. Right-click `Main.java` → **Run As → Java Application**
2. Add these VM arguments (Run → Run Configurations → Arguments tab → VM args):
```
--module-path /path/to/javafx-sdk/lib --add-modules javafx.controls,javafx.fxml,javafx.graphics
```

---

## 🗺️ Navigation

| Page | What it shows |
|------|--------------|
| **Home** | Full-screen Nishan store hero image |
| **Blog** | 4 section cards: Supermarket, Bakery, Inventory, Sales |
| **Info** | Nishan logo + client contact details |

Clicking **Supermarket** card → opens the Product Management module (full CRUD with table view)

---

## ✅ What's Working (Phase 3)

- [x] JavaFX UI with professional navbar
- [x] Home page with hero image
- [x] Blog page with 4 photo cards
- [x] Info page with client details
- [x] MySQL connection
- [x] Product: Add, Update, Delete, Load All
- [x] Products TableView with click-to-edit
- [x] Full database schema with all ER entities
- [x] Sample seed data

---

*Nishan Supermarket | COMP333 | Birzeit University*
