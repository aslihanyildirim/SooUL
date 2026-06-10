# SOOUL Supabase Kullanim Rehberi

## 1. SQL semasini kur

Supabase Dashboard'da:

1. Sol menuden `SQL Editor` ac.
2. `New query` sec.
3. Projedeki [supabase_setup.sql](C:/SooUL/docs/supabase_setup.sql) dosyasinin tamamini yapistir.
4. `Run` butonuna bas.

Bu islem sunlari kurar:

- `profiles`
- `therapists`
- `therapist_availability`
- `appointments`
- `mood_entries`
- `support_categories`
- `support_tips`
- `daily_stories`
- `user_login_events`
- RLS guvenlik kurallari
- Yeni kullanici kaydolunca otomatik profil olusturan trigger

## 2. Kullanici kaydi nasil kalici olur?

Kullanici hesaplari `auth.users` icinde tutulur. Profil detaylari `profiles` tablosuna yazilir.

Bu sayede:

- Kullanici telefonda kaydolur.
- Veri Supabase'e gider.
- Kullanici baska telefonda giris yaparsa ayni profil, randevu ve mood verileri geri gelir.

Room/SQLite sadece cihazdaki hizli cache olarak kalir.

## 3. API bilgilerini nereden alacaksin?

Supabase Dashboard'da:

1. `Project Settings`
2. `API`
3. `Project URL`
4. `anon public` veya `publishable` key

Android tarafina sadece public/anon key konur. `service_role` key uygulamaya asla konmaz.

## 4. Android projesinde nereye yazilacak?

Su dosyada build config alanlari var:

[app/build.gradle.kts](C:/SooUL/app/build.gradle.kts)

Su alanlar Supabase bilgilerinle degisecek:

```kotlin
buildConfigField("String", "SOOUL_API_BASE_URL", "\"https://SENIN-PROJE-ID.supabase.co/\"")
```

Bir sonraki entegrasyon adiminda ayrica sunu ekleyecegiz:

```kotlin
buildConfigField("String", "SUPABASE_ANON_KEY", "\"SENIN-ANON-KEY\"")
```

## 5. Web ve app nasil birbirine baglanacak?

Ikisi de ayni Supabase projesini kullanacak:

```text
SOOUL Android App ----\
                       -> Supabase Auth + PostgreSQL
SOOUL Web App --------/
```

Web tarafinda da Android tarafinda da ayni tablolar kullanilir:

- Profil: `profiles`
- Randevular: `appointments`
- Mood tracker: `mood_entries`
- Giriş kayıtları: `user_login_events`
- Hekimler: `therapists`
- Destek pratikleri: `support_tips`
- Gunluk story/not: `daily_stories`

## 6. Supabase panelinde verileri nasil gorursun?

Sol menuden:

1. `Table Editor`
2. Tablo sec:
   - `profiles`
   - `appointments`
   - `mood_entries`
   - `therapists`
   - `user_login_events`

Burada tum kayitlari gorsel tablo halinde gorebilirsin.

## 7. Guvenlik mantigi

RLS kurallari sunu yapar:

- Her kullanici sadece kendi profilini gorur.
- Her kullanici sadece kendi randevularini gorur.
- Her kullanici sadece kendi mood kayitlarini gorur.
- Her kullanici sadece kendi giris kayitlarini gorur.
- Hekim ve destek listeleri giris yapan kullanicilara okunabilir olur.

Supabase dokumanlari RLS icin `auth.uid()` kullanilmasini onerir; bu projedeki SQL de ayni mantikla hazirlandi.
