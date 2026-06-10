-- SOOUL RLS verification
-- Supabase SQL Editor'da calistir. RLS durumu ve policy sayilarini rapora koyabilirsin.

select
  schemaname,
  tablename,
  rowsecurity as rls_enabled,
  (
    select count(*)
    from pg_policies policies
    where policies.schemaname = tables.schemaname
      and policies.tablename = tables.tablename
  ) as policy_count
from pg_tables tables
where schemaname = 'public'
  and tablename in (
    'profiles',
    'therapists',
    'therapist_availability',
    'appointments',
    'mood_entries',
    'support_categories',
    'support_tips',
    'daily_stories',
    'user_login_events'
  )
order by tablename;
