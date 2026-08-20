-- User-scoped RLS for the schedule app.
-- Apply this in Supabase SQL editor. It is idempotent.

create or replace function public.set_user_id_from_auth()
returns trigger
language plpgsql
as $$
begin
    new.user_id := auth.uid();
    return new;
end;
$$;

create or replace function public.touch_updated_at()
returns trigger
language plpgsql
as $$
begin
    new.updated_at := timezone('utc', now());
    return new;
end;
$$;

alter table if exists public.tasks add column if not exists user_id uuid references auth.users(id);
alter table if exists public.categories add column if not exists user_id uuid references auth.users(id);
alter table if exists public.recurrence_rules add column if not exists user_id uuid references auth.users(id);
alter table if exists public.task_occurrences add column if not exists user_id uuid references auth.users(id);
alter table if exists public.app_settings add column if not exists user_id uuid references auth.users(id);

drop trigger if exists tasks_set_user_id_from_auth on public.tasks;
create trigger tasks_set_user_id_from_auth
before insert on public.tasks
for each row
execute function public.set_user_id_from_auth();

drop trigger if exists categories_set_user_id_from_auth on public.categories;
create trigger categories_set_user_id_from_auth
before insert on public.categories
for each row
execute function public.set_user_id_from_auth();

drop trigger if exists recurrence_rules_set_user_id_from_auth on public.recurrence_rules;
create trigger recurrence_rules_set_user_id_from_auth
before insert on public.recurrence_rules
for each row
execute function public.set_user_id_from_auth();

drop trigger if exists task_occurrences_set_user_id_from_auth on public.task_occurrences;
create trigger task_occurrences_set_user_id_from_auth
before insert on public.task_occurrences
for each row
execute function public.set_user_id_from_auth();

drop trigger if exists app_settings_set_user_id_from_auth on public.app_settings;
create trigger app_settings_set_user_id_from_auth
before insert on public.app_settings
for each row
execute function public.set_user_id_from_auth();

alter table if exists public.tasks enable row level security;
alter table if exists public.categories enable row level security;
alter table if exists public.recurrence_rules enable row level security;
alter table if exists public.task_occurrences enable row level security;
alter table if exists public.app_settings enable row level security;

drop policy if exists "tasks_select_own" on public.tasks;
drop policy if exists "tasks_insert_own" on public.tasks;
drop policy if exists "tasks_update_own" on public.tasks;
drop policy if exists "tasks_delete_own" on public.tasks;
create policy "tasks_select_own"
    on public.tasks
    for select
    to authenticated
    using (auth.uid() = user_id);
create policy "tasks_insert_own"
    on public.tasks
    for insert
    to authenticated
    with check (auth.uid() = user_id);
create policy "tasks_update_own"
    on public.tasks
    for update
    to authenticated
    using (auth.uid() = user_id)
    with check (auth.uid() = user_id);
create policy "tasks_delete_own"
    on public.tasks
    for delete
    to authenticated
    using (auth.uid() = user_id);

drop policy if exists "categories_select_own" on public.categories;
drop policy if exists "categories_insert_own" on public.categories;
drop policy if exists "categories_update_own" on public.categories;
drop policy if exists "categories_delete_own" on public.categories;
create policy "categories_select_own"
    on public.categories
    for select
    to authenticated
    using (auth.uid() = user_id);
create policy "categories_insert_own"
    on public.categories
    for insert
    to authenticated
    with check (auth.uid() = user_id);
create policy "categories_update_own"
    on public.categories
    for update
    to authenticated
    using (auth.uid() = user_id)
    with check (auth.uid() = user_id);
create policy "categories_delete_own"
    on public.categories
    for delete
    to authenticated
    using (auth.uid() = user_id);

drop policy if exists "recurrence_rules_select_own" on public.recurrence_rules;
drop policy if exists "recurrence_rules_insert_own" on public.recurrence_rules;
drop policy if exists "recurrence_rules_update_own" on public.recurrence_rules;
drop policy if exists "recurrence_rules_delete_own" on public.recurrence_rules;
create policy "recurrence_rules_select_own"
    on public.recurrence_rules
    for select
    to authenticated
    using (auth.uid() = user_id);
create policy "recurrence_rules_insert_own"
    on public.recurrence_rules
    for insert
    to authenticated
    with check (auth.uid() = user_id);
create policy "recurrence_rules_update_own"
    on public.recurrence_rules
    for update
    to authenticated
    using (auth.uid() = user_id)
    with check (auth.uid() = user_id);
create policy "recurrence_rules_delete_own"
    on public.recurrence_rules
    for delete
    to authenticated
    using (auth.uid() = user_id);

drop policy if exists "task_occurrences_select_own" on public.task_occurrences;
drop policy if exists "task_occurrences_insert_own" on public.task_occurrences;
drop policy if exists "task_occurrences_update_own" on public.task_occurrences;
drop policy if exists "task_occurrences_delete_own" on public.task_occurrences;
create policy "task_occurrences_select_own"
    on public.task_occurrences
    for select
    to authenticated
    using (auth.uid() = user_id);
create policy "task_occurrences_insert_own"
    on public.task_occurrences
    for insert
    to authenticated
    with check (auth.uid() = user_id);
create policy "task_occurrences_update_own"
    on public.task_occurrences
    for update
    to authenticated
    using (auth.uid() = user_id)
    with check (auth.uid() = user_id);
create policy "task_occurrences_delete_own"
    on public.task_occurrences
    for delete
    to authenticated
    using (auth.uid() = user_id);

drop policy if exists "app_settings_select_own" on public.app_settings;
drop policy if exists "app_settings_insert_own" on public.app_settings;
drop policy if exists "app_settings_update_own" on public.app_settings;
drop policy if exists "app_settings_delete_own" on public.app_settings;
create policy "app_settings_select_own"
    on public.app_settings
    for select
    to authenticated
    using (auth.uid() = user_id);
create policy "app_settings_insert_own"
    on public.app_settings
    for insert
    to authenticated
    with check (auth.uid() = user_id);
create policy "app_settings_update_own"
    on public.app_settings
    for update
    to authenticated
    using (auth.uid() = user_id)
    with check (auth.uid() = user_id);
create policy "app_settings_delete_own"
    on public.app_settings
    for delete
    to authenticated
    using (auth.uid() = user_id);

drop trigger if exists tasks_touch_updated_at_trigger on public.tasks;
create trigger tasks_touch_updated_at_trigger
before update on public.tasks
for each row
execute function public.touch_updated_at();

drop trigger if exists categories_touch_updated_at_trigger on public.categories;
create trigger categories_touch_updated_at_trigger
before update on public.categories
for each row
execute function public.touch_updated_at();

drop trigger if exists recurrence_rules_touch_updated_at_trigger on public.recurrence_rules;
create trigger recurrence_rules_touch_updated_at_trigger
before update on public.recurrence_rules
for each row
execute function public.touch_updated_at();

drop trigger if exists task_occurrences_touch_updated_at_trigger on public.task_occurrences;
create trigger task_occurrences_touch_updated_at_trigger
before update on public.task_occurrences
for each row
execute function public.touch_updated_at();

drop trigger if exists app_settings_touch_updated_at_trigger on public.app_settings;
create trigger app_settings_touch_updated_at_trigger
before update on public.app_settings
for each row
execute function public.touch_updated_at();

create index if not exists idx_tasks_user_id on public.tasks(user_id);
create index if not exists idx_categories_user_id on public.categories(user_id);
create index if not exists idx_recurrence_rules_user_id on public.recurrence_rules(user_id);
create index if not exists idx_task_occurrences_user_id on public.task_occurrences(user_id);
create index if not exists idx_app_settings_user_id on public.app_settings(user_id);

-- ──────────────────────────────────────────────────────────
-- Data fix: backfill user_id for rows created before RLS was applied.
-- IMPORTANT: replace '<YOUR_AUTH_UID>' with the actual auth.users.id
-- from Supabase Dashboard → Authentication → Users.
-- Run this ONCE after applying the migration above.
-- ──────────────────────────────────────────────────────────
-- update public.tasks    set user_id = '<YOUR_AUTH_UID>' where user_id is null;
-- update public.categories set user_id = '<YOUR_AUTH_UID>' where user_id is null;
-- update public.recurrence_rules set user_id = '<YOUR_AUTH_UID>' where user_id is null;
-- update public.task_occurrences set user_id = '<YOUR_AUTH_UID>' where user_id is null;
-- update public.app_settings set user_id = '<YOUR_AUTH_UID>' where user_id is null;
