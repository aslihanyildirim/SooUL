-- SOOUL Supabase setup
-- Supabase Dashboard > SQL Editor > New query icine komple yapistirip calistir.
-- Kullanici hesaplari Supabase Auth'ta tutulur; bu public tablolar uygulama verilerini tutar.

create extension if not exists "pgcrypto";

create table if not exists public.profiles (
  id uuid primary key references auth.users(id) on delete cascade,
  full_name text not null default '',
  phone text not null default '',
  birth_date date,
  emergency_contact text not null default '',
  notes text not null default '',
  avatar_url text not null default '',
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);

create table if not exists public.therapists (
  id uuid primary key default gen_random_uuid(),
  name text not null,
  specialty text not null,
  rating numeric(2,1) not null default 0,
  image_url text not null default '',
  support_tips text not null default '',
  is_active boolean not null default true,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);

create table if not exists public.therapist_availability (
  id uuid primary key default gen_random_uuid(),
  therapist_id uuid not null references public.therapists(id) on delete cascade,
  weekday int not null check (weekday between 1 and 7),
  start_time time not null,
  end_time time not null,
  slot_minutes int not null default 45
);

create table if not exists public.appointments (
  id uuid primary key default gen_random_uuid(),
  user_id uuid not null references auth.users(id) on delete cascade,
  therapist_id uuid not null references public.therapists(id),
  therapist_name text not null,
  appointment_date date not null,
  appointment_time time not null,
  format text not null default 'Online Görüşme',
  status text not null default 'scheduled',
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now(),
  unique (therapist_id, appointment_date, appointment_time)
);

create table if not exists public.mood_entries (
  id uuid primary key default gen_random_uuid(),
  user_id uuid not null references auth.users(id) on delete cascade,
  entry_date date not null,
  score int not null check (score between 1 and 10),
  note text not null default '',
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now(),
  unique (user_id, entry_date)
);

create table if not exists public.support_categories (
  id uuid primary key default gen_random_uuid(),
  name text not null unique,
  sort_order int not null default 0
);

create table if not exists public.support_tips (
  id uuid primary key default gen_random_uuid(),
  category_id uuid references public.support_categories(id) on delete set null,
  title text not null,
  category text not null default '',
  body text not null,
  duration_minutes int not null default 5,
  sort_order int not null default 0
);

create table if not exists public.daily_stories (
  id uuid primary key default gen_random_uuid(),
  title text not null,
  message text not null,
  mood text not null default '',
  background_color text not null default '',
  active_from date,
  active_to date,
  sort_order int not null default 0
);

create table if not exists public.user_login_events (
  id uuid primary key default gen_random_uuid(),
  user_id uuid not null references auth.users(id) on delete cascade,
  platform text not null default 'android-webview',
  created_at timestamptz not null default now()
);

create index if not exists idx_appointments_user_date on public.appointments(user_id, appointment_date);
create index if not exists idx_appointments_therapist_date on public.appointments(therapist_id, appointment_date);
create index if not exists idx_mood_entries_user_date on public.mood_entries(user_id, entry_date);
create index if not exists idx_therapists_specialty on public.therapists(specialty);

alter table public.profiles enable row level security;
alter table public.therapists enable row level security;
alter table public.therapist_availability enable row level security;
alter table public.appointments enable row level security;
alter table public.mood_entries enable row level security;
alter table public.support_categories enable row level security;
alter table public.support_tips enable row level security;
alter table public.daily_stories enable row level security;
alter table public.user_login_events enable row level security;

drop policy if exists "Users read own profile" on public.profiles;
create policy "Users read own profile"
on public.profiles for select
to authenticated
using ((select auth.uid()) = id);

drop policy if exists "Users update own profile" on public.profiles;
create policy "Users update own profile"
on public.profiles for update
to authenticated
using ((select auth.uid()) = id)
with check ((select auth.uid()) = id);

drop policy if exists "Users insert own profile" on public.profiles;
create policy "Users insert own profile"
on public.profiles for insert
to authenticated
with check ((select auth.uid()) = id);

drop policy if exists "Authenticated users read active therapists" on public.therapists;
create policy "Authenticated users read active therapists"
on public.therapists for select
to authenticated
using (is_active = true);

drop policy if exists "Authenticated users read availability" on public.therapist_availability;
create policy "Authenticated users read availability"
on public.therapist_availability for select
to authenticated
using (true);

drop policy if exists "Users read own appointments" on public.appointments;
create policy "Users read own appointments"
on public.appointments for select
to authenticated
using ((select auth.uid()) = user_id);

drop policy if exists "Users create own appointments" on public.appointments;
create policy "Users create own appointments"
on public.appointments for insert
to authenticated
with check ((select auth.uid()) = user_id);

drop policy if exists "Users update own appointments" on public.appointments;
create policy "Users update own appointments"
on public.appointments for update
to authenticated
using ((select auth.uid()) = user_id)
with check ((select auth.uid()) = user_id);

drop policy if exists "Users delete own appointments" on public.appointments;
create policy "Users delete own appointments"
on public.appointments for delete
to authenticated
using ((select auth.uid()) = user_id);

drop policy if exists "Users read own moods" on public.mood_entries;
create policy "Users read own moods"
on public.mood_entries for select
to authenticated
using ((select auth.uid()) = user_id);

drop policy if exists "Users create own moods" on public.mood_entries;
create policy "Users create own moods"
on public.mood_entries for insert
to authenticated
with check ((select auth.uid()) = user_id);

drop policy if exists "Users update own moods" on public.mood_entries;
create policy "Users update own moods"
on public.mood_entries for update
to authenticated
using ((select auth.uid()) = user_id)
with check ((select auth.uid()) = user_id);

drop policy if exists "Authenticated users read support categories" on public.support_categories;
create policy "Authenticated users read support categories"
on public.support_categories for select
to authenticated
using (true);

drop policy if exists "Authenticated users read support tips" on public.support_tips;
create policy "Authenticated users read support tips"
on public.support_tips for select
to authenticated
using (true);

drop policy if exists "Authenticated users read daily stories" on public.daily_stories;
create policy "Authenticated users read daily stories"
on public.daily_stories for select
to authenticated
using (active_from is null or active_from <= current_date);

drop policy if exists "Users read own login events" on public.user_login_events;
create policy "Users read own login events"
on public.user_login_events for select
to authenticated
using ((select auth.uid()) = user_id);

drop policy if exists "Users create own login events" on public.user_login_events;
create policy "Users create own login events"
on public.user_login_events for insert
to authenticated
with check ((select auth.uid()) = user_id);

create or replace function public.handle_new_user_profile()
returns trigger
language plpgsql
security definer
set search_path = public
as $$
begin
  insert into public.profiles (id, full_name)
  values (new.id, coalesce(new.raw_user_meta_data->>'display_name', ''))
  on conflict (id) do nothing;
  return new;
end;
$$;

drop trigger if exists on_auth_user_created on auth.users;
create trigger on_auth_user_created
after insert on auth.users
for each row execute function public.handle_new_user_profile();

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
  ('Psk. Dan. Mina Soyer', 'Mindfulness Temelli Terapi', 4.8, 'Dikkatini bugüne nazikçe geri getirmek küçük ama güçlü bir pratiktir.'),
  ('Dr. Alara Tınaz', 'Panik Atak ve Kriz Müdahalesi', 4.9, 'Panik anında hedef kontrol etmek değil, güvenli şekilde dalganın geçmesine eşlik etmektir.'),
  ('Uzm. Psk. Ceren Uslu', 'Kadın Ruh Sağlığı ve Öz Bakım', 4.8, 'Öz bakım, ertelediğin ihtiyaçlarını ciddiye almaya başladığın yerdir.'),
  ('Dr. Ozan Derin', 'Travma Sonrası Büyüme', 4.7, 'İyileşme çizgisel değil; bazen geri dönüşler de sürecin parçasıdır.'),
  ('Uzm. Psk. Yasemin Er', 'Sosyal Kaygı ve Özgüven', 4.6, 'Cesaret, kaygı yokken değil kaygıyla birlikte küçük adım atınca büyür.'),
  ('Psk. Dan. Sarp Işık', 'Aile Sistemi ve Ebeveynlik', 4.8, 'Aile içinde güvenli bağ, duyulma ve sınırların birlikte kurulmasıyla güçlenir.')
on conflict do nothing;

insert into public.support_categories (name, sort_order)
values
  ('Kaygı', 1),
  ('Panik', 2),
  ('Farkındalık', 3),
  ('Uyku', 4),
  ('Öz Şefkat', 5),
  ('İlişki', 6),
  ('Odak', 7)
on conflict (name) do nothing;

insert into public.support_tips (title, category, body, duration_minutes, sort_order)
values
  ('4-7-8 nefes egzersizi', 'Kaygı', 'Burnundan 4 saniye nefes al, 7 saniye tut, 8 saniyede yavaşça ver.', 3, 1),
  ('5-4-3-2-1 topraklanma', 'Panik', 'Gördüğün, duyduğun ve dokunduğun şeyleri adlandırarak ana dön.', 5, 2),
  ('Duygu günlüğü', 'Farkındalık', 'Bugünkü duygunu, tetikleyicisini ve kendine söyleyeceğin nazik cümleyi yaz.', 8, 3),
  ('Yumuşak uyku rutini', 'Uyku', 'Ekranı bırak, ışığı azalt, üç yavaş nefes al ve günün kapanış cümlesini yaz.', 10, 4),
  ('Şefkatli iç ses', 'Öz Şefkat', 'Kendine en yakın arkadaşına kuracağın cümleyi kur ve bunu bir kez sesli oku.', 6, 5),
  ('İlişki molası', 'İlişki', 'Cevap vermeden önce duyduğun şeyi bir cümleyle tekrar et: Seni doğru anladıysam...', 4, 6),
  ('Tek görev odağı', 'Odak', 'Sadece bir küçük görevi seç, 12 dakika zamanlayıcı aç ve bitince kısa bir mola ver.', 12, 7),
  ('Beden taraması', 'Farkındalık', 'Ayaklardan başa doğru bedendeki gerginlik noktalarını fark et, değiştirmeye çalışma.', 7, 8),
  ('Kaygı kanıt tablosu', 'Kaygı', 'Aklındaki düşünceyi yaz; lehindeki ve aleyhindeki kanıtları iki sütunda listele.', 9, 9),
  ('Panikte güvenli cümle', 'Panik', 'Bu bir dalga, geçecek. Şu an nefes alabiliyorum. Bedenim beni korumaya çalışıyor.', 3, 10),
  ('Mini öz bakım listesi', 'Öz Şefkat', 'Su iç, yüzünü yıka, pencereye yaklaş ve bugün için tek nazik adımı seç.', 5, 11),
  ('Akşam kapanış notu', 'Uyku', 'Bugünden yanında götürmek istemediğin şeyi yaz ve defteri kapat.', 6, 12);

insert into public.daily_stories (title, message, mood, sort_order)
values
  ('Fazla Düşünme', 'Olayları zihninde tekrar tekrar büyütmek çoğu zaman durumun kendisinden daha yorucudur.', 'Dinginlik', 1),
  ('Duygularına Yer Aç', 'Her duygu sende duyulmak ister. Bugün ona küçük bir alan aç.', 'Kabul', 2),
  ('Nazik Kal', 'Bugün her şeyi çözmek zorunda değilsin. Küçük bir mola da ilerlemedir.', 'Şefkat', 3),
  ('Köklen', 'Bir ağacın toprağa tutunduğu gibi sen de bugün küçük bir rutine tutunabilirsin.', 'Güven', 4),
  ('Sınırlarını Duy', 'Hayır demek uzaklaşmak değil, kendini duyduğun yeri korumaktır.', 'Sınır', 5),
  ('Yavaş İlerle', 'Hızlı olmak zorunda değilsin. Sürdürülebilir olan adım da değerlidir.', 'Sabır', 6),
  ('Nefese Dön', 'Zihin çok konuştuğunda nefes sade bir kapı olur. Bir kez içeri dön.', 'Sakinlik', 7),
  ('Kendini Seç', 'Bugün küçük bir seçimle bile kendinin yanında durabilirsin.', 'Öz Değer', 8);
