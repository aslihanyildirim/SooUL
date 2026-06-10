# SOOUL Database Schema

Bu sema iki katmanli tasarlanir:

- Remote SQL: Kullanici hesabi, hekimler, randevular ve mood kayitlari burada kalir. Cihaz degisse bile veri burada oldugu icin kullanici ayni hesapla devam eder.
- Android Room: Remote SQL'in cihazdaki hizli/offline kopyasidir. Tek basina kalici hesap sistemi degildir.

```mermaid
erDiagram
  USERS ||--o| USER_PROFILES : owns
  USERS ||--o{ APPOINTMENTS : books
  USERS ||--o{ MOOD_ENTRIES : tracks
  THERAPISTS ||--o{ APPOINTMENTS : receives
  THERAPISTS ||--o{ THERAPIST_AVAILABILITY : offers
  SUPPORT_CATEGORIES ||--o{ SUPPORT_TIPS : groups
  USERS ||--o{ USER_SESSIONS : logs_in

  USERS {
    uuid id PK
    string email UK
    string password_hash
    string display_name
    string role
    datetime created_at
    datetime updated_at
  }

  USER_PROFILES {
    uuid user_id PK,FK
    string full_name
    string phone
    date birth_date
    string emergency_contact
    text notes
    datetime updated_at
  }

  THERAPISTS {
    uuid id PK
    string name
    string specialty
    decimal rating
    string image_url
    text support_tips
    boolean is_active
    datetime updated_at
  }

  THERAPIST_AVAILABILITY {
    uuid id PK
    uuid therapist_id FK
    int weekday
    time start_time
    time end_time
    int slot_minutes
  }

  APPOINTMENTS {
    uuid id PK
    uuid user_id FK
    uuid therapist_id FK
    date appointment_date
    time appointment_time
    string format
    string status
    datetime created_at
    datetime updated_at
  }

  MOOD_ENTRIES {
    uuid id PK
    uuid user_id FK
    date entry_date
    int score
    text note
    datetime created_at
  }

  SUPPORT_CATEGORIES {
    uuid id PK
    string name
    int sort_order
  }

  SUPPORT_TIPS {
    uuid id PK
    uuid category_id FK
    string title
    text body
    int duration_minutes
    int sort_order
  }

  USER_SESSIONS {
    uuid id PK
    uuid user_id FK
    string refresh_token_hash
    datetime expires_at
    datetime created_at
  }
```

## Cross-device data

Kaydolan kullanicinin cihaz degisse bile sabit kalmasi icin kayit islemi Android Room'a degil, remote backend'e yazilmalidir. Room sadece cache olarak kullanilir.

Onerilen akis:

1. Kullanici kayit olur.
2. Android `POST /auth/register` ile backend'e gider.
3. Backend kullaniciyi remote SQL'e kaydeder ve token dondurur.
4. Android token'i guvenli alanda saklar, kullanici profilini Room'a cache'ler.
5. Yeni cihazda login yapilinca backend ayni kullaniciyi dondurur.

## Minimum API endpoints

- `POST /auth/register`
- `POST /auth/login`
- `GET /users/me`
- `PATCH /users/me/profile`
- `GET /therapists`
- `GET /support-tips`
- `GET /stories/daily`
- `GET /appointments`
- `POST /appointments`
- `DELETE /appointments/{id}`
- `GET /mood-entries`
- `PUT /mood-entries/{date}`
