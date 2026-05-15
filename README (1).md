# Grama Suvidha — AI-Powered Smart Village Assistance

> A citizen-facing Android application that enables residents of gram panchayats to report civic issues, track complaint resolution, and connect with the relevant government department — all in their preferred language.

---

## 📱 App Screenshots

### Splash / Welcome Screen
The entry point of the app. Citizens choose their role (Citizen or Department), and can switch the interface language between English, Kannada, and Hindi.

<p align="center">
  <img src="screenshots/IMG-20260515-WA0039.jpg" width="220" alt="Splash / Role Selection Screen"/>
  &nbsp;&nbsp;
  <img src="screenshots/IMG-20260515-WA0046.jpg" width="220" alt="Language Selection Dialog"/>
</p>

---

### Citizen Login & Registration
Existing citizens log in with email and password. New users register with their name, address, phone (OTP-verified), and village/area selection.

<p align="center">
  <img src="screenshots/IMG-20260515-WA0048.jpg" width="220" alt="Citizen Login"/>
  &nbsp;&nbsp;
  <img src="screenshots/IMG-20260515-WA0040.jpg" width="220" alt="Create Account"/>
</p>

---

### Citizen Home Dashboard
After login, citizens can quickly access: Report Complaint, Complaint History, Announcements, Emergency Contacts, and their User Profile.

<p align="center">
  <img src="screenshots/IMG-20260515-WA0047.jpg" width="220" alt="Citizen Home Dashboard"/>
</p>

---

### Report Complaint Form
Citizens fill in the complaint title (with voice input support), landmark, ward number, description, category (Road Damage, Garbage Issue, Water Leakage, etc.), and street. They can upload a photo/video and tag their GPS location.

<p align="center">
  <img src="screenshots/IMG-20260515-WA0051.jpg" width="220" alt="Complaint Form - Street Selection"/>
  &nbsp;&nbsp;
  <img src="screenshots/IMG-20260515-WA0052.jpg" width="220" alt="Complaint Form - Category Selection"/>
  &nbsp;&nbsp;
  <img src="screenshots/IMG-20260515-WA0053.jpg" width="220" alt="Complaint Form - Submit"/>
</p>

---

### Complaint History
Citizens can track all their previously filed complaints, see their current status (Pending / In Progress / Resolved), priority level, and deadlines.

<p align="center">
  <img src="screenshots/IMG-20260515-WA0049.jpg" width="220" alt="Complaint History"/>
</p>

---

### Department Login & Dashboard
Department staff (Road, Water, Electricity, Sanitation, Street Light, Drainage) log in via their own portal. The dashboard shows all complaints assigned to their department, with the ability to update status, add work notes, and upload before/after media.

<p align="center">
  <img src="screenshots/IMG-20260515-WA0042.jpg" width="220" alt="Department Login"/>
  &nbsp;&nbsp;
  <img src="screenshots/IMG-20260515-WA0045.jpg" width="220" alt="Department Selection Dropdown"/>
  &nbsp;&nbsp;
  <img src="screenshots/IMG-20260515-WA0043.jpg" width="220" alt="Department Dashboard"/>
</p>

---

### Emergency Contacts & User Profile
Quick-dial emergency numbers (Police 100, Ambulance 102, Fire Station 101, Panchayat Office). User profile shows name, phone, email, area and allows language switching.

<p align="center">
  <img src="screenshots/IMG-20260515-WA0054.jpg" width="220" alt="Emergency Contacts"/>
  &nbsp;&nbsp;
  <img src="screenshots/IMG-20260515-WA0050.jpg" width="220" alt="User Profile"/>
</p>

---

## 🏗️ Tech Stack

| Layer | Technology |
|---|---|
| Platform | Android (Kotlin) |
| Backend / DB | Firebase Firestore |
| Auth | Firebase Authentication (Email + OTP) |
| Storage | Firebase Storage (images & videos) |
| Location | Google Fused Location Provider |
| Voice Input | Android SpeechRecognizer |
| AI Priority | Keyword-based auto-detection (High / Medium / Low) |
| Multilingual | Locale strings — English, Kannada (kn), Hindi |

---

## 🚀 Getting Started

### Prerequisites
- Android Studio Hedgehog or later
- JDK 17+
- A Firebase project with Firestore, Auth, and Storage enabled

### Setup

```bash
# 1. Clone the repo
git clone https://github.com/your-org/grama-suvidha.git

# 2. Open in Android Studio
# File → Open → select the project root

# 3. Add your google-services.json to app/
# (Download from your Firebase console)

# 4. Build & Run
./gradlew assembleDebug
```

### Firebase Collections

| Collection | Description |
|---|---|
| `users` | Citizen profiles (name, phone, email, area, address) |
| `departmentUsers` | Staff accounts linked to a specific department |
| `complaints` | All filed complaints with status, media URLs, geo-coordinates |
| `announcements` | Panchayat announcements shown to citizens |

---

## ✨ Key Features

- **Dual-role app** — separate flows for Citizens and Department Staff
- **AI-powered priority assignment** — auto-classifies complaints as High / Medium / Low based on title, description, and category keywords
- **Voice-to-text** input for complaint title and description
- **Photo + Video evidence** — citizens and departments can each upload before/after media
- **GPS location tagging** — coordinates saved with every complaint
- **OTP phone verification** during registration
- **Multilingual UI** — English, ಕನ್ನಡ, हिंदी
- **Real-time status tracking** — Pending → In Progress → Resolved
- **Emergency contacts** — one-tap calling for Police, Ambulance, Fire Station, Panchayat Office
- **Deadline tracking** — complaints show expected resolution date

---

## 📂 Project Structure

```
app/src/main/java/.../
├── models/
│   ├── Complaint.kt
│   ├── User.kt
│   ├── DepartmentUser.kt
│   ├── Announcement.kt
│   └── EmergencyContact.kt
├── fragments/
│   ├── HomeFragment.kt
│   ├── HistoryFragment.kt
│   ├── AnnouncementsFragment.kt
│   └── ProfileFragment.kt
├── adapters/
│   ├── ComplaintAdapter.kt
│   ├── DepartmentComplaintAdapter.kt
│   ├── AnnouncementAdapter.kt
│   └── EmergencyAdapter.kt
├── viewmodels/
│   └── ComplaintViewModel.kt
├── utils/
│   └── LocaleHelper.kt
├── RoleSelectionActivity.kt
├── LoginActivity.kt
├── RegisterActivity.kt
├── ReportComplaintActivity.kt
├── DepartmentLoginActivity.kt
├── DepartmentRegisterActivity.kt
├── DepartmentDashboardActivity.kt
└── EmergencyContactsActivity.kt
```

---

## 📄 License

MIT License — see [LICENSE](LICENSE) for details.

---

*Built for gram panchayats of Karnataka. Empowering every citizen to improve their village.*
