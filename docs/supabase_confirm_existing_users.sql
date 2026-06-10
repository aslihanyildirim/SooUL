-- SOOUL auth repair for local/demo testing
-- Supabase SQL Editor'da calistir.
-- Mevcut Auth kullanicilarini dogrulanmis sayar ve public profil/giris kaydi olusturur.
-- Canli urunde e-posta dogrulamasini acik tutmak isteyebilirsin; bu dosya test/demo akis icindir.

update auth.users
set email_confirmed_at = coalesce(email_confirmed_at, now())
where email_confirmed_at is null;

insert into public.profiles (id, full_name, created_at, updated_at)
select
  users.id,
  coalesce(
    users.raw_user_meta_data->>'display_name',
    users.raw_user_meta_data->>'full_name',
    users.email,
    'SOOUL Kullanıcısı'
  ),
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

insert into public.user_login_events (user_id, platform)
select users.id, 'manual-auth-confirm'
from auth.users users
where not exists (
  select 1
  from public.user_login_events events
  where events.user_id = users.id
);

select 'auth.users' as table_name, count(*) as total from auth.users
union all
select 'profiles', count(*) from public.profiles
union all
select 'user_login_events', count(*) from public.user_login_events;
