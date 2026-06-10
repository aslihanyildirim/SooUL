-- SOOUL Supabase debug
-- SQL Editor'da calistir. Sonuc tablolarinda sayilari goreceksin.

select 'auth.users count' as check_name, count(*)::text as value
from auth.users;

select 'public.profiles count before' as check_name, count(*)::text as value
from public.profiles;

select
  id,
  email,
  raw_user_meta_data,
  email_confirmed_at,
  created_at
from auth.users
order by created_at desc
limit 20;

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
select users.id, 'manual-debug-backfill'
from auth.users users
where not exists (
  select 1
  from public.user_login_events events
  where events.user_id = users.id
);

select 'public.profiles count after' as check_name, count(*)::text as value
from public.profiles;

select 'public.user_login_events count after' as check_name, count(*)::text as value
from public.user_login_events;

select *
from public.profiles
order by created_at desc
limit 20;
