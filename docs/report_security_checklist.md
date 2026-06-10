# SOOUL rapor guvenlik ve senkron kontrolu

Bu notlar raporun eksikler bolumunu kapatmak icin kullanilabilir. Ekran goruntusu veya rapor metninde API anahtari degeri acik yazilmamalidir; yalnizca "Supabase publishable/anon key" seklinde maskeli ifade edilmelidir.

## RLS

RLS durumu `docs/supabase_rls_check.sql` ile kontrol edilir. Beklenen sonuc:

- `profiles`, `appointments`, `mood_entries`, `user_login_events` tablolarinda RLS acik olmalidir.
- Her kullanici yalnizca kendi profil, randevu, mood ve giris kaydini okuyup/yazabilmelidir.
- `therapists`, `therapist_availability`, `support_categories`, `support_tips`, `daily_stories` herkese okunabilir, yonetim tarafindan yazilabilir veri olarak tasarlanmistir.

## Veri senkronu

Web tarayici ve Android WebView ayni Supabase projesine baglanir. Kayit, giris, profil, randevu ve mood verileri ayni uzak veritabanina gider.

Android WebView icin randevu kaydi sirasinda baglanti koparsa Room icinde `pending_web_appointments` kuyruguna yazilir. Uygulama tekrar randevulari okudugunda bekleyen kayitlari Supabase'e gondermeyi dener.

## Auth notu

Test/demo akisinda Supabase email confirmation acik kalirsa kullanici Auth tablosuna kaydolabilir ama oturum token'i alamadigi icin giris yapamaz. Demo icin:

- Authentication > Providers > Email icinden Confirm email kapatilabilir.
- Mevcut test kullanicilari icin `docs/supabase_confirm_existing_users.sql` calistirilabilir.

Canli urunde e-posta dogrulamasi tekrar acilabilir.

## Test notu

Unit testler rapor hazirlik kontrollerini kapsar:

- RLS kontrol SQL'inin gerekli tablolari kapsadigi
- Rapor guvenlik notunda API anahtar degerinin acik yazilmadigi
- Giris ekraninda marka adinin `SOOUL` oldugu

UI testleri icin Android WebView acilis, auth ekraninin gorunurlugu ve randevu formu akisi genisletilebilir.
