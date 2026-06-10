-- SOOUL RLS fix for profile, appointment, mood and journal writes.
-- Run in Supabase Dashboard > SQL Editor.

alter table public.profiles enable row level security;
alter table public.appointments enable row level security;
alter table public.mood_entries enable row level security;

create table if not exists public.journal_entries (
  id uuid primary key default gen_random_uuid(),
  user_id uuid not null references auth.users(id) on delete cascade,
  title text not null,
  content text not null,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now(),
  sync_status text not null default 'SYNCED'
);

alter table public.journal_entries enable row level security;

drop policy if exists "Users read own profile" on public.profiles;
create policy "Users read own profile" on public.profiles
for select to authenticated
using ((select auth.uid()) = id);

drop policy if exists "Users insert own profile" on public.profiles;
create policy "Users insert own profile" on public.profiles
for insert to authenticated
with check ((select auth.uid()) = id);

drop policy if exists "Users update own profile" on public.profiles;
create policy "Users update own profile" on public.profiles
for update to authenticated
using ((select auth.uid()) = id)
with check ((select auth.uid()) = id);

drop policy if exists "Users read own appointments" on public.appointments;
create policy "Users read own appointments" on public.appointments
for select to authenticated
using ((select auth.uid()) = user_id);

drop policy if exists "Users create own appointments" on public.appointments;
create policy "Users create own appointments" on public.appointments
for insert to authenticated
with check ((select auth.uid()) = user_id);

drop policy if exists "Users update own appointments" on public.appointments;
create policy "Users update own appointments" on public.appointments
for update to authenticated
using ((select auth.uid()) = user_id)
with check ((select auth.uid()) = user_id);

drop policy if exists "Users delete own appointments" on public.appointments;
create policy "Users delete own appointments" on public.appointments
for delete to authenticated
using ((select auth.uid()) = user_id);

drop policy if exists "Users read own moods" on public.mood_entries;
create policy "Users read own moods" on public.mood_entries
for select to authenticated
using ((select auth.uid()) = user_id);

drop policy if exists "Users create own moods" on public.mood_entries;
create policy "Users create own moods" on public.mood_entries
for insert to authenticated
with check ((select auth.uid()) = user_id);

drop policy if exists "Users update own moods" on public.mood_entries;
create policy "Users update own moods" on public.mood_entries
for update to authenticated
using ((select auth.uid()) = user_id)
with check ((select auth.uid()) = user_id);

drop policy if exists "Users read own journals" on public.journal_entries;
create policy "Users read own journals" on public.journal_entries
for select to authenticated
using ((select auth.uid()) = user_id);

drop policy if exists "Users create own journals" on public.journal_entries;
create policy "Users create own journals" on public.journal_entries
for insert to authenticated
with check ((select auth.uid()) = user_id);

drop policy if exists "Users update own journals" on public.journal_entries;
create policy "Users update own journals" on public.journal_entries
for update to authenticated
using ((select auth.uid()) = user_id)
with check ((select auth.uid()) = user_id);

drop policy if exists "Users delete own journals" on public.journal_entries;
create policy "Users delete own journals" on public.journal_entries
for delete to authenticated
using ((select auth.uid()) = user_id);

