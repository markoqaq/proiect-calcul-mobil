# 📱 TaskMaster - Aplicație ToDo List

## 📋 Descriere Aplicație

Am dezvoltat **TaskMaster** pentru că mereu am avut probleme cu organizarea task-urilor mele zilnice - uitam de deadline-uri, nu știam ce am de făcut și pierdeam timpul cu notițe pe hârtie. Așa că am zis să fac o aplicație care să mă ajute cu asta.

Aplicația e făcută în Kotlin cu Jetpack Compose (pentru că e mai modern decât XML-ul clasic și voiam să învăț ceva nou). Practic poți să-ți adaugi task-uri, să le marchezi ca făcute, să setezi deadline-uri și prioritizări. Am integrat și un API extern (DummyJSON) ca să demonstrez că știu să lucrez cu Retrofit și să fac request-uri HTTP.

Ce mi s-a părut cel mai interesant a fost partea de WorkManager pentru sincronizare în background - aplicația verifică periodic dacă ai deadline-uri apropiate și îți trimite notificări. Pentru stocare locală, am creat o clasă numită `TaskLocalDataSource` care salvează toate task-urile într-un fișier JSON folosind biblioteca Gson. Practic, de fiecare dată când adaugi sau modifici un task, clasa convertește lista de task-uri în format JSON și o scrie în fișierul `tasks.json` din memoria internă a aplicației. Când deschizi aplicația, citește fișierul și îl convertește înapoi în obiecte Kotlin. E o soluție simplă dar eficientă, și funcționează perfect pentru scopul aplicației.

### Funcționalități principale:
- ✅ **Autentificare** - Login local sau prin API (DummyJSON)
- ✅ **CRUD Task-uri** - Creare, citire, actualizare și ștergere task-uri
- ✅ **Status Task** - Marcare ca finalizat/în așteptare
- ✅ **Prioritizare** - 3 nivele de prioritate (Scăzută, Medie, Înaltă)
- ✅ **Deadline** - Setare dată și oră limită
- ✅ **Sincronizare** - Sync cu API-ul DummyJSON
- ✅ **Notificări** - Alerte pentru deadline-uri apropiate
- ✅ **Filtrare** - Vizualizare toate/active/finalizate
- ✅ **Stocare locală** - Persistența datelor offline

---

## 📸 Capturi de Ecran

### Ecran Login
```
┌─────────────────────────────────┐
│     ╭───────────────────╮       │
│     │   ✓ TaskMaster    │       │
│     ╰───────────────────╯       │
│                                 │
│  ┌─────────────────────────┐    │
│  │  👤  Utilizator         │    │
│  └─────────────────────────┘    │
│                                 │
│  ┌─────────────────────────┐    │
│  │  🔒  Parolă         👁   │    │
│  └─────────────────────────┘    │
│                                 │
│  ○ Autentificare API            │
│                                 │
│  ┌─────────────────────────┐    │
│  │       CONECTARE         │    │
│  └─────────────────────────┘    │
│                                 │
│  ┌─────────────────────────┐    │
│  │ 💡 Credențiale Test     │    │
│  │ Utilizator: emilys      │    │
│  │ Parolă: emilyspass      │    │
│  └─────────────────────────┘    │
└─────────────────────────────────┘
```
- Design modern cu gradient albastru
- Logo circular cu umbră
- Opțiune login local sau API
- Card cu hint pentru credențiale

### Ecran Principal - Lista Task-uri
```
┌─────────────────────────────────┐
│ ▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓ │
│  Salut, Emil! 👋          🔄 ⋮ │
│  Ai 5 task-uri de făcut        │
│ ▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓ │
│                                 │
│ ┌───────┐ ┌───────┐ ┌───────┐  │
│ │  📋   │ │  ⏰   │ │  ✅   │  │
│ │  12   │ │   5   │ │   7   │  │
│ │ Total │ │Active │ │ Done  │  │
│ └───────┘ └───────┘ └───────┘  │
│                                 │
│ [Toate(12)] [Active(5)] [Done]  │
│                                 │
│ ┌─────────────────────────────┐ │
│ │▌ ○ Cumpărături             🗑│ │
│ │   Lista de cumpărături       │ │
│ │   📅 17 Ian, 18:00           │ │
│ └─────────────────────────────┘ │
│                                 │
│ ┌─────────────────────────────┐ │
│ │▌ ✓ Proiect facultate       🗑│ │
│ │   Finalizare documentație    │ │
│ └─────────────────────────────┘ │
│                                 │
│ ┌─────────────────────────────┐ │
│ │▌ ○ Meeting echipă          🗑│ │
│ │   ⚠️ Întârziat: 15 Ian       │ │
│ └─────────────────────────────┘ │
│                            ╭───╮│
│                            │ + ││
│                            ╰───╯│
└─────────────────────────────────┘
```
- Header cu gradient și salut personalizat
- 3 carduri statistici colorate
- Filtre cu chip-uri
- Task-uri cu indicator prioritate colorat
- Checkbox circular animat
- Badge deadline cu culori (normal/întârziat)
- FAB pentru adăugare task

---

## 📊 Punctaj Autoevaluare - Tehnologii Utilizate

| Cerință | Tehnologie Implementată | Punctaj |
|---------|------------------------|---------|
| **Minim 2 Activity** | `LoginActivity` + `MainActivity` | ✅ 1p |
| **Web Access** | Retrofit + OkHttp pentru API calls | ✅ 1p |
| **Autentificare** | Local (DataStore) + API (DummyJSON /auth/login) | ✅ 1p |
| **Liste (RecyclerView)** | `LazyColumn` cu Jetpack Compose | ✅ 1p |
| **Threads** | Kotlin Coroutines (viewModelScope, Dispatchers.IO) | ✅ 1p |
| **Services** | WorkManager - SyncWorker, DeadlineCheckWorker | ✅ 1p |
| **Storage** | JSON File Storage + DataStore Preferences | ✅ 1p |
| **Kotlin Coroutines** | Flow, StateFlow, suspend functions | ✅ 1p |
| **Retrofit** | GET, POST, PUT, DELETE pe DummyJSON API | ✅ 1p |
| **Notificări** | NotificationHelper + NotificationChannel | ✅ 1p |

### Total: **10/10 puncte**

---

## 🛠️ Tehnologii & Biblioteci

| Categorie | Tehnologie |
|-----------|------------|
| **Limbaj** | Kotlin |
| **UI Framework** | Jetpack Compose + Material 3 |
| **Arhitectură** | MVVM (Model-View-ViewModel) |
| **Networking** | Retrofit 2.9.0 + OkHttp 4.12.0 |
| **Serializare** | Gson 2.10.1 |
| **Async** | Kotlin Coroutines + Flow |
| **Local Storage** | JSON File + DataStore Preferences |
| **Background** | WorkManager 2.9.0 |
| **Navigation** | Navigation Compose 2.7.7 |
| **Build** | Gradle Kotlin DSL + AGP 9.0.0 |

---

## 🌐 API Utilizat

**Base URL:** `https://dummyjson.com/`

| Endpoint | Metodă | Descriere |
|----------|--------|-----------|
| `/auth/login` | POST | Autentificare utilizator |
| `/todos` | GET | Obține lista de todo-uri |
| `/todos/add` | POST | Adaugă todo nou |
| `/todos/{id}` | PUT | Actualizează todo |
| `/todos/{id}` | DELETE | Șterge todo |

---

## 📁 Structura Proiectului

```
com.example.proiectcalculmobil/
├── 📱 LoginActivity.kt          # Ecran autentificare
├── 📱 MainActivity.kt           # Ecran principal cu lista
├── 📱 TodoApplication.kt        # Application class
│
├── 📂 data/
│   ├── 📂 model/
│   │   └── Task.kt              # Model date task
│   ├── 📂 local/
│   │   └── TaskLocalDataSource.kt # Stocare JSON locală
│   ├── 📂 remote/
│   │   ├── TodoApiService.kt    # Interfață Retrofit
│   │   ├── TodoDto.kt           # Data Transfer Objects
│   │   └── RetrofitClient.kt    # Configurare Retrofit
│   └── 📂 repository/
│       ├── TaskRepository.kt    # Repository pattern
│       └── AuthRepository.kt    # Autentificare
│
├── 📂 viewmodel/
│   ├── TaskViewModel.kt         # ViewModel pentru task-uri
│   └── AuthViewModel.kt         # ViewModel pentru auth
│
├── 📂 ui/
│   ├── 📂 components/
│   │   ├── TaskList.kt          # Componenta listă
│   │   └── TaskDialog.kt        # Dialog add/edit
│   └── 📂 theme/
│       ├── Color.kt             # Paletă culori
│       ├── Theme.kt             # Tema aplicației
│       └── Type.kt              # Tipografie
│
├── 📂 notification/
│   ├── NotificationHelper.kt    # Creare notificări
│   └── NotificationReceiver.kt  # Broadcast receiver
│
└── 📂 worker/
    ├── SyncWorker.kt            # Sincronizare background
    └── DeadlineCheckWorker.kt   # Verificare deadline-uri
```

---

## 👨‍💻 Autor

Proiect realizat pentru colocviul **Aplicații Mobile**

**Data:** Ianuarie 2026

---

## 📝 Note

- Aplicația funcționează **offline-first** - datele sunt stocate local
- Sincronizarea cu API-ul se face în background și manual
- Notificările necesită permisiune pe Android 13+
- Design responsive cu suport pentru dark mode
