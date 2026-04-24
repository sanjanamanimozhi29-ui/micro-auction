# 🎓 Campus Auction — Micro Auction System for Students
## A JavaFX Desktop Application

---

## ✅ Prerequisites
| Tool       | Version  | Download |
|------------|----------|----------|
| Java JDK   | 17+      | https://adoptium.net |
| Maven      | 3.8+     | https://maven.apache.org |
| IntelliJ IDEA | Any (Community or Ultimate) | https://jetbrains.com/idea |

---

## 🚀 How to Open & Run in IntelliJ IDEA

### Step 1 — Open Project
1. Launch IntelliJ IDEA
2. Click **"Open"** (or File → Open)
3. Navigate to the `micro-auction/` folder
4. Select the `pom.xml` file → click **"Open as Project"**
5. Wait for Maven to download dependencies (needs internet, ~1-2 minutes)

### Step 2 — Set SDK
1. Go to **File → Project Structure → Project**
2. Set **SDK** to Java 17 (or higher)
3. Click OK

### Step 3 — Run the App
**Option A — Maven (Recommended)**
1. Open the Maven panel (right side → "Maven")
2. Expand: `Plugins → javafx → javafx:run`
3. Double-click `javafx:run`

**Option B — Run Configuration**
1. Open `src/main/java/com/auction/MainApp.java`
2. Click the green ▶ Run button next to `main()`
3. If you see a module error, go to:
   `Run → Edit Configurations → VM Options`
   and add:
   ```
   --module-path "PATH_TO_JAVAFX_LIB" --add-modules javafx.controls,javafx.fxml,javafx.graphics
   ```

**Option C — Terminal**
```bash
cd micro-auction
mvn javafx:run
```

---

## 🔑 Demo Login Credentials

| Role    | Email                  | Password  |
|---------|------------------------|-----------|
| Admin   | admin@college.edu      | admin123  |
| Student | arjun@college.edu      | pass123   |
| Student | priya@college.edu      | pass123   |
| Student | ravi@college.edu       | pass123   |
| Student | sneha@college.edu      | pass123   |

> Use the **Quick Login buttons** on the login screen for one-click access!

---

## 📦 Project Structure
```
micro-auction/
├── pom.xml                          ← Maven configuration
└── src/main/
    ├── java/com/auction/
    │   ├── MainApp.java             ← Application entry point
    │   ├── model/
    │   │   ├── User.java
    │   │   ├── Item.java
    │   │   └── Bid.java
    │   ├── service/
    │   │   └── AuctionService.java  ← All business logic + in-memory data
    │   └── ui/
    │       ├── LoginScreen.java     ← Login & Registration
    │       ├── DashboardScreen.java ← Main screen with tabs
    │       ├── AuctionDetailScreen.java ← Bid placement + history
    │       └── AdminScreen.java     ← Admin panel
    └── resources/
        └── styles.css               ← Dark theme stylesheet
```

---

## 🌟 Features

### For Students
- 🔐 **Login / Register** with college email validation (@college.edu only)
- 🏷️ **Browse active auctions** with search & category filter
- 💰 **Place bids** with quick-bid buttons (+₹10, +₹50, etc.)
- ⏱️ **Live countdown timers** on every auction card
- ➕ **List items** for auction with custom emoji icon
- 🏆 **View won items** in the Won tab
- 📊 **Bid history** per auction

### For Admin
- 👥 **User management** — view and remove users
- 📦 **Item management** — remove inappropriate listings
- 📊 **Bid activity** — monitor all bids platform-wide
- 📈 **Stats dashboard** — active auctions, total volume, counts

### Smart Features
- ⚡ **Anti-sniping**: A bid in the last 30 seconds extends the auction by 2 minutes
- 🔄 **Auto-refresh**: Dashboard refreshes every 15 seconds
- 🔒 **Auto-close**: Expired auctions automatically marked as CLOSED
- 🛡️ **Sellers can't bid** on their own items

---

## 🛠️ Technology Stack

| Layer     | Technology                    |
|-----------|-------------------------------|
| Language  | Java 17                       |
| UI        | JavaFX 17 (programmatic, no FXML) |
| Styling   | JavaFX CSS (dark theme)       |
| Data      | In-memory (no DB required)    |
| Build     | Maven 3.8+                    |
| IDE       | IntelliJ IDEA                 |

> **Note**: This version uses in-memory data for simplicity. To add MySQL persistence,
> integrate Spring Data JPA + a `@Repository` layer in `AuctionService`.

---

## 📸 Screens
1. **Login Screen** — Split panel with branding + form, quick-login buttons
2. **Dashboard** — Tabbed: Active Auctions, My Bids, Sell Item, Won Items, Admin
3. **Auction Detail** — Item info, live countdown, bid placement, bid history
4. **Admin Panel** — Stats cards + user/item/bid management tables

---

## 🎓 For Viva Explanation

> "This is a JavaFX desktop application for campus auctions. Students can list used items
> like books and calculators, set a base price and auction duration, and other students can
> bid on them. The system validates bids — they must be higher than the current highest bid
> and placed before the auction ends. When time runs out, the highest bidder wins. There's
> also an anti-sniping feature: bids in the last 30 seconds extend the auction by 2 minutes.
> The admin can monitor all users, items, and bids from the admin panel."
