-- SOOUL quick repair
-- Supabase SQL Editor'da calistir.
-- Mevcut Authentication -> Users hesaplarini public.profiles tablosuna geri doldurur.

insert into public.profiles (id, full_name, created_at, updated_at)
select
  users.id,
  coalesce(
    users.raw_user_meta_data->>'display_name',
    users.raw_user_meta_data->>'full_name',
    users.email,
    'SOOUL Kullanıcısı'
  ) as full_name,
  now(),
  now()
from auth.users users
on conflict (id) do update
set
  full_name = case
    when public.profiles.full_name = '' then excluded.full_name
    else public.profiles.full_name
  end,
  updated_at = now();

-- Test amacli: mevcut kullanicilar icin gorunur bir giris kaydi olusturur.
insert into public.user_login_events (user_id, platform)
select users.id, 'supabase-backfill'
from auth.users users
where not exists (
  select 1
  from public.user_login_events events
  where events.user_id = users.id
);

insert into public.therapists (name, specialty, rating, support_tips)
values
  ('Dr. Deniz Acar', 'Klinik Psikoloji ve Travma Terapisi', 4.9, 'Zorlayıcı anlarda önce bedeni sakinleştir: nefes, su ve güvenli bir yer.'),
  ('Uzm. Psk. Elif Saran', 'Bilişsel Davranışçı Terapi ve Kaygı', 4.8, 'Düşünceyi yakala, kanıtı ara, daha dengeli bir cümle kur.'),
  ('Dr. Mert Kaya', 'Aile Danışmanlığı ve Çift Terapisi', 4.7, 'İlişkide önce duyulmak, sonra çözüm aramak iyileştirir.'),
  ('Uzm. Psk. Selin Ergin', 'Çocuk ve Ergen Psikolojisi', 4.9, 'Duygu, davranışın altındaki ihtiyacı gösterir; önce ihtiyacı dinle.'),
  ('Dr. Bora Yıldız', 'Bağımlılık Danışmanlığı', 4.6, 'Değişim büyük kararlarla değil, tekrar eden küçük seçimlerle başlar.'),
  ('Uzm. Psk. Nehir Demir', 'Farkındalık ve Stres Yönetimi', 4.8, 'Anda kalmak zihni susturmak değil, olanı fark etmektir.'),
  ('Dr. Ece Arman', 'EMDR ve Yas Danışmanlığı', 4.9, 'Yas dalgalar halinde gelir; dalga geçene kadar kendine tutunacak şeyler seç.'),
  ('Uzm. Psk. Arda Güneş', 'Depresyon ve Öz Şefkat', 4.7, 'Enerjin azsa hedefi küçült; küçük hedef de gerçek ilerlemedir.'),
  ('Psk. Dan. Lara Koç', 'Somatik Terapi ve Beden Farkındalığı', 4.8, 'Bedenin bazen zihinden önce konuşur; omuzlarını, çeneni ve nefesini fark et.'),
  ('Dr. İrem Başar', 'Uyku, Kaygı ve Duygu Düzenleme', 4.9, 'Uyku rutini, sinir sistemine güvenli bir ritim hatırlatır.'),
  ('Uzm. Psk. Kerem Aksoy', 'Şema Terapi ve İlişki Örüntüleri', 4.7, 'Tekrar eden döngüler fark edildiğinde değişim için alan açılır.'),
  ('Psk. Dan. Mina Soyer', 'Mindfulness Temelli Terapi', 4.8, 'Dikkatini bugüne nazikçe geri getirmek küçük ama güçlü bir pratiktir.')
on conflict do nothing;

insert into public.support_tips (title, category, body, duration_minutes, sort_order)
values
  ('4-7-8 nefes egzersizi', 'Kaygı', 'Burnundan 4 saniye nefes al, 7 saniye tut, 8 saniyede yavaşça ver.', 3, 1),
  ('5-4-3-2-1 topraklanma', 'Panik', 'Gördüğün, duyduğun ve dokunduğun şeyleri adlandırarak ana dön.', 5, 2),
  ('Duygu günlüğü', 'Farkındalık', 'Bugünkü duygunu, tetikleyicisini ve kendine söyleyeceğin nazik cümleyi yaz.', 8, 3),
  ('Yumuşak uyku rutini', 'Uyku', 'Ekranı bırak, ışığı azalt, üç yavaş nefes al ve günün kapanış cümlesini yaz.', 10, 4),
  ('Şefkatli iç ses', 'Öz Şefkat', 'Kendine en yakın arkadaşına kuracağın cümleyi kur ve bunu bir kez sesli oku.', 6, 5),
  ('Tek görev odağı', 'Odak', 'Sadece bir küçük görevi seç, 12 dakika zamanlayıcı aç ve bitince kısa mola ver.', 12, 6);

insert into public.daily_stories (title, message, mood, sort_order)
values
  ('Fazla Düşünme', 'Olayları zihninde tekrar tekrar büyütmek çoğu zaman durumun kendisinden daha yorucudur.', 'Dinginlik', 1),
  ('Duygularına Yer Aç', 'Her duygu sende duyulmak ister. Bugün ona küçük bir alan aç.', 'Kabul', 2),
  ('Nazik Kal', 'Bugün her şeyi çözmek zorunda değilsin. Küçük bir mola da ilerlemedir.', 'Şefkat', 3),
  ('Köklen', 'Bir ağacın toprağa tutunduğu gibi sen de bugün küçük bir rutine tutunabilirsin.', 'Güven', 4),
  ('Nefese Dön', 'Zihin çok konuştuğunda nefes sade bir kapı olur. Bir kez içeri dön.', 'Sakinlik', 5);
