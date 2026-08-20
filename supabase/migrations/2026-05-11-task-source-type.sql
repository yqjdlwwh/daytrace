-- Backfill task source type for web and mobile clients.
-- Apply this after the auth/RLS migration if the tasks table does not yet have source_type.

alter table if exists public.tasks
add column if not exists source_type text;

update public.tasks
set source_type = coalesce(source_type, 'single')
where source_type is null;

alter table if exists public.tasks
alter column source_type set default 'single';

alter table if exists public.tasks
alter column source_type set not null;
