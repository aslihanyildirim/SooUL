-- SOOUL profiles RLS repair
-- Supabase SQL Editor'da calistir.
-- "permission denied for table profiles" hatasi icin profiles tablosunun RLS ve policy setini yeniler.

alter table public.profiles enable row level security;

drop policy if exists "Users read own profile" on public.profiles;
create policy "Users read own profile"
on public.profiles for select
to authenticated
using ((select auth.uid()) = id);

drop policy if exists "Users insert own profile" on public.profiles;
create policy "Users insert own profile"
on public.profiles for insert
to authenticated
with check ((select auth.uid()) = id);

drop policy if exists "Users update own profile" on public.profiles;
create policy "Users update own profile"
on public.profiles for update
to authenticated
using ((select auth.uid()) = id)
with check ((select auth.uid()) = id);

grant usage on schema public to anon, authenticated;
grant select, insert, update on public.profiles to authenticated;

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
set updated_at = now();
