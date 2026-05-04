-- Legacy bootstrap schema for the simplified client.
-- See 2026-03-19_full_schema_upgrade.sql for the cloud-first expansion.

create table if not exists public.tasks (
    id text primary key,
    title text not null,
    is_completed boolean not null default false,
    sort_order double precision not null default 1,
    category text not null check (category in ('work', 'life')),
    created_at timestamptz not null default timezone('utc', now()),
    updated_at timestamptz not null default timezone('utc', now())
);

create index if not exists tasks_status_sort_idx
    on public.tasks (is_completed, sort_order);

create index if not exists tasks_category_idx
    on public.tasks (category);

alter table public.tasks enable row level security;

drop policy if exists "public_can_read_tasks" on public.tasks;
create policy "public_can_read_tasks"
    on public.tasks
    for select
    to anon
    using (true);

drop policy if exists "public_can_insert_tasks" on public.tasks;
create policy "public_can_insert_tasks"
    on public.tasks
    for insert
    to anon
    with check (true);

drop policy if exists "public_can_update_tasks" on public.tasks;
create policy "public_can_update_tasks"
    on public.tasks
    for update
    to anon
    using (true)
    with check (true);
