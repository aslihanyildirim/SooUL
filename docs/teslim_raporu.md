# SOOUL Teslim Raporu

## Mimari
SOOUL offline-first mantıkla çalışan Android + WebView tabanlı bir ruh sağlığı takip uygulamasıdır. Launcher `WebAppActivity` olduğu için web panel ve mobil uygulama aynı `app/src/main/assets/web` arayüzünü kullanır. Android tarafında Room, DAO, Retrofit ve Supabase REST API bağlantısı bulunur.

## Veri Akışı
1. Kullanıcı giriş yapar ve Supabase access token alınır.
2. Web/App arayüzü mood, randevu, profil, günlük, hedef ve rozet verilerini gösterir.
3. Veri önce local cache/Room tarafında korunur.
4. İnternet ve RLS izni varsa Supabase REST API'ye gönderilir.
5. Hata varsa kayıt PENDING/local kalır, kullanıcı verisi kaybolmaz.

## API Endpoint Tablosu
| İşlem | Endpoint | Method |
|---|---|---|
| Hekimler | `/rest/v1/therapists` | GET |
| Randevu listeleme | `/rest/v1/appointments` | GET |
| Randevu ekleme | `/rest/v1/appointments` | POST |
| Randevu güncelleme | `/rest/v1/appointments` | PATCH |
| Randevu silme | `/rest/v1/appointments` | DELETE |
| Mood listeleme | `/rest/v1/mood_entries` | GET |
| Mood ekleme/güncelleme | `/rest/v1/mood_entries` | POST upsert |
| Profil ekleme/güncelleme | `/rest/v1/profiles` | POST upsert |
| Günlük | `/rest/v1/journal_entries` | GET/POST/PATCH/DELETE |
| Hikayeler | `/rest/v1/daily_stories` | GET |

## JSON Örnekleri
Randevu POST:
```json
{
  "user_id": "auth-user-uuid",
  "therapist_id": "therapist-uuid",
  "therapist_name": "Dr. Deniz Acar",
  "appointment_date": "2026-06-12",
  "appointment_time": "10:45",
  "format": "Online Görüşme",
  "status": "scheduled"
}
```

Profil upsert:
```json
{
  "id": "auth-user-uuid",
  "full_name": "Kullanıcı",
  "phone": "555",
  "birth_date": "2000-01-01",
  "emergency_contact": "Acil kişi",
  "notes": "Not",
  "avatar_url": "data:image/png;base64,..."
}
```

## Entity / DAO / Repository
- `Appointment`, `MoodEntry`, `Therapist`, `DailyStory`, `UserProfile` mevcut Room modelleridir.
- `JournalEntity`, `GoalEntity`, `AchievementEntity` gelişmiş özellikler için eklendi.
- `SoulDao` randevu, mood, destek ve pending randevu sorgularını içerir.
- `AppointmentRepository` DTO tabanlı doğru Supabase randevu POST akışını gösterir.
- `ApiResult` sealed class ile Loading/Success/Error mantığı kuruldu.

## Web Panel Özellikleri
- Dashboard metrikleri
- Randevu oluşturma, listeleme, silme
- Mood seçme ve haftalık bar görünümü
- Mood line chart ve dağılım grafiği
- Akıllı mood yorumu
- Günlük ekleme/listeleme/silme/arama
- Hedef ekleme/listeleme/ilerleme yüzdesi
- Başarım/rozet listesi
- Mood, günlük ve randevu CSV export
- Aylık rapor indirme

## Offline Çalışma
Mood, randevu ve profil verileri local olarak saklanır. Supabase RLS veya bağlantı hatası olduğunda kullanıcı verisi kaybolmaz. Android bridge tarafında profil fotoğrafı ve profil bilgileri SharedPreferences içinde korunur; randevular pending olarak saklanır.

## Güvenlik
Supabase anon key client tarafında kullanılabilir, ancak RLS zorunludur. Kullanıcıya özel tablolar `auth.uid() = user_id` veya profile için `auth.uid() = id` politikalarıyla korunur. Gerekli SQL dosyası: `docs/supabase_rls_profiles_appointments_fix.sql`.

## Test Senaryoları
- Kayıt/giriş yapılır.
- Mood seçilir, grafikler güncellenir.
- Randevu oluşturulur, takvim ve liste güncellenir.
- Profil bilgisi ve fotoğraf kaydedilir.
- Günlük yazısı eklenir, aranır, silinir.
- Hedef eklenir, ilerleme barı görünür.
- CSV ve aylık rapor indirilir.
- Supabase RLS kapalı/hatalı olduğunda local kayıt kaybolmaz.

## Sunum Cümlesi
Uygulama offline-first mimariyle çalışır. Kullanıcı verileri önce yerel cache/Room tarafında saklanır. İnternet bağlantısı olduğunda Repository veya Web bridge katmanı Retrofit/Supabase REST API ile iletişim kurar. API'den gelen güncel veriler yerel duruma işlenir. Böylece kullanıcı internet yokken de eski verilere erişebilir, bağlantı veya izin düzeldiğinde pending kayıtlar senkronize edilir.

