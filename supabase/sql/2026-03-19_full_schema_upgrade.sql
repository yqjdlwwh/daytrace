-- Cloud-first schema upgrade for the full schedule model.
-- This script keeps the legacy public.tasks columns intact while adding
-- the normalized cloud schema used by future app screens.

create table if not exists public.categories (
    id text primary key,
    name text not null,
    color text,
    sort_order integer not null default 0,
    is_deleted boolean not null default false,
    created_at timestamptz not null default timezone('utc', now()),
    updated_at timestamptz not null default timezone('utc', now())
);

alter table if exists public.categories enable row level security;

insert into public.categories (id, name, color, sort_order, is_deleted)
values
    ('work', '工作', '#5BC0BE', 1, false),
    ('life', '生活', '#F4A261', 2, false)
on conflict (id) do update
set
    name = excluded.name,
    color = excluded.color,
    sort_order = excluded.sort_order,
    is_deleted = false;

create or replace function public.touch_updated_at()
returns trigger
language plpgsql
as $$
begin
    new.updated_at := timezone('utc', now());
    return new;
end;
$$;

create or replace function public.sync_task_compatibility()
returns trigger
language plpgsql
as $$
begin
    if new.description is null then
        new.description := '';
    end if;

    if new.task_date is null then
        new.task_date := current_date;
    end if;

    if new.is_all_day is null then
        new.is_all_day := false;
    end if;

    if tg_op = 'INSERT' then
        if new.status is null then
            new.status := case when coalesce(new.is_completed, false) then 'completed' else 'active' end;
        end if;

        if new.is_completed is null then
            new.is_completed := new.status = 'completed';
        elsif new.is_completed then
            new.status := 'completed';
        elsif new.status = 'completed' then
            new.is_completed := true;
        end if;
    else
        if new.status is distinct from old.status then
            new.is_completed := new.status = 'completed';
        elsif new.is_completed is distinct from old.is_completed then
            new.status := case when new.is_completed then 'completed' else 'active' end;
        else
            new.is_completed := new.status = 'completed';
        end if;
    end if;

    if new.importance_level is null then
        new.importance_level := 0;
    end if;

    if new.urgency_level is null then
        new.urgency_level := 0;
    end if;

    if new.sort_order is null then
        new.sort_order := 1;
    end if;

    if new.source_type is null then
        new.source_type := 'single';
    end if;

    if new.is_deleted is null then
        new.is_deleted := false;
    end if;

    if new.version is null then
        new.version := 1;
    end if;

    if tg_op = 'INSERT' then
        if new.category_id is null and new.category is not null then
            new.category_id := new.category;
        end if;

        if new.category is null and new.category_id is not null then
            if new.category_id in ('work', 'life') then
                new.category := new.category_id;
            else
                new.category := 'work';
            end if;
        end if;

        if new.category is null then
            new.category := 'work';
        end if;

        if new.category_id is null then
            new.category_id := new.category;
        end if;

        if new.category_id not in ('work', 'life') then
            new.category := 'work';
        end if;
    else
        if new.category_id is distinct from old.category_id then
            if new.category_id in ('work', 'life') then
                new.category := new.category_id;
            else
                new.category := 'work';
            end if;
        elsif new.category is distinct from old.category then
            new.category_id := new.category;
        end if;

        if new.category is null then
            new.category := 'work';
        end if;

        if new.category_id is null then
            new.category_id := new.category;
        end if;

        if new.category_id not in ('work', 'life') then
            new.category := 'work';
        end if;
    end if;

    new.updated_at := timezone('utc', now());
    return new;
end;
$$;

alter table if exists public.tasks
    add column if not exists description text not null default '',
    add column if not exists category_id text,
    add column if not exists task_date date not null default current_date,
    add column if not exists task_time time,
    add column if not exists is_all_day boolean not null default false,
    add column if not exists status text not null default 'active',
    add column if not exists display_color text,
    add column if not exists importance_level integer not null default 0,
    add column if not exists urgency_level integer not null default 0,
    add column if not exists source_type text not null default 'single',
    add column if not exists recurrence_rule_id text,
    add column if not exists is_deleted boolean not null default false,
    add column if not exists version integer not null default 1;

update public.tasks
set
    description = coalesce(description, ''),
    task_date = coalesce(task_date, created_at::date, current_date),
    is_all_day = coalesce(is_all_day, false),
    status = case when coalesce(is_completed, false) then 'completed' else coalesce(status, 'active') end,
    importance_level = coalesce(importance_level, 0),
    urgency_level = coalesce(urgency_level, 0),
    source_type = coalesce(source_type, 'single'),
    is_deleted = coalesce(is_deleted, false),
    version = coalesce(version, 1),
    category_id = coalesce(category_id, category)
where true;

do $$
begin
    if not exists (
        select 1
        from pg_constraint
        where conname = 'tasks_category_id_fkey'
    ) then
        alter table public.tasks
            add constraint tasks_category_id_fkey
            foreign key (category_id)
            references public.categories(id)
            on delete set null;
    end if;
end;
$$;

do $$
begin
    if not exists (
        select 1
        from pg_constraint
        where conname = 'tasks_status_check'
    ) then
        alter table public.tasks
            add constraint tasks_status_check
            check (status in ('active', 'completed', 'archived'));
    end if;

    if not exists (
        select 1
        from pg_constraint
        where conname = 'tasks_source_type_check'
    ) then
        alter table public.tasks
            add constraint tasks_source_type_check
            check (source_type in ('single', 'recurring_master'));
    end if;

    if not exists (
        select 1
        from pg_constraint
        where conname = 'tasks_importance_level_check'
    ) then
        alter table public.tasks
            add constraint tasks_importance_level_check
            check (importance_level in (0, 1));
    end if;

    if not exists (
        select 1
        from pg_constraint
        where conname = 'tasks_urgency_level_check'
    ) then
        alter table public.tasks
            add constraint tasks_urgency_level_check
            check (urgency_level in (0, 1));
    end if;
end;
$$;

drop trigger if exists tasks_sync_compatibility_trigger on public.tasks;
create trigger tasks_sync_compatibility_trigger
before insert or update on public.tasks
for each row
execute function public.sync_task_compatibility();

create index if not exists idx_categories_sort_order
    on public.categories (sort_order);

create index if not exists idx_categories_updated_at
    on public.categories (updated_at);

drop trigger if exists categories_touch_updated_at_trigger on public.categories;
create trigger categories_touch_updated_at_trigger
before update on public.categories
for each row
execute function public.touch_updated_at();

create index if not exists idx_tasks_task_date
    on public.tasks (task_date);

create index if not exists idx_tasks_category_id
    on public.tasks (category_id);

create index if not exists idx_tasks_status
    on public.tasks (status);

create index if not exists idx_tasks_sort_order
    on public.tasks (sort_order);

create index if not exists idx_tasks_updated_at
    on public.tasks (updated_at);

create table if not exists public.recurrence_rules (
    id text primary key,
    task_id text not null unique references public.tasks(id) on delete cascade,
    frequency text not null,
    interval_value integer not null default 1,
    weekdays text,
    monthday integer,
    custom_payload text,
    end_type text not null default 'never',
    end_date date,
    occurrence_limit integer,
    is_deleted boolean not null default false,
    created_at timestamptz not null default timezone('utc', now()),
    updated_at timestamptz not null default timezone('utc', now())
);

alter table if exists public.recurrence_rules enable row level security;

do $$
begin
    if not exists (
        select 1
        from pg_constraint
        where conname = 'recurrence_rules_frequency_check'
    ) then
        alter table public.recurrence_rules
            add constraint recurrence_rules_frequency_check
            check (frequency in ('daily', 'weekly', 'monthly', 'yearly', 'custom'));
    end if;

    if not exists (
        select 1
        from pg_constraint
        where conname = 'recurrence_rules_end_type_check'
    ) then
        alter table public.recurrence_rules
            add constraint recurrence_rules_end_type_check
            check (end_type in ('never', 'date', 'count'));
    end if;
end;
$$;

drop trigger if exists recurrence_rules_touch_updated_at_trigger on public.recurrence_rules;
create trigger recurrence_rules_touch_updated_at_trigger
before update on public.recurrence_rules
for each row
execute function public.touch_updated_at();

create index if not exists idx_recurrence_rules_task_id
    on public.recurrence_rules (task_id);

create index if not exists idx_recurrence_rules_updated_at
    on public.recurrence_rules (updated_at);

create table if not exists public.task_occurrences (
    id text primary key,
    task_id text not null references public.tasks(id) on delete cascade,
    recurrence_rule_id text not null references public.recurrence_rules(id) on delete cascade,
    occurrence_date date not null,
    occurrence_time time,
    status text not null default 'active',
    override_title text,
    override_description text,
    override_color text,
    sort_order double precision not null default 1,
    is_deleted boolean not null default false,
    created_at timestamptz not null default timezone('utc', now()),
    updated_at timestamptz not null default timezone('utc', now()),
    version integer not null default 1
);

alter table if exists public.task_occurrences enable row level security;

do $$
begin
    if not exists (
        select 1
        from pg_constraint
        where conname = 'task_occurrences_status_check'
    ) then
        alter table public.task_occurrences
            add constraint task_occurrences_status_check
            check (status in ('active', 'completed', 'skipped'));
    end if;
end;
$$;

drop trigger if exists task_occurrences_touch_updated_at_trigger on public.task_occurrences;
create trigger task_occurrences_touch_updated_at_trigger
before update on public.task_occurrences
for each row
execute function public.touch_updated_at();

create index if not exists idx_task_occurrences_task_id
    on public.task_occurrences (task_id);

create index if not exists idx_task_occurrences_occurrence_date
    on public.task_occurrences (occurrence_date);

create index if not exists idx_task_occurrences_status
    on public.task_occurrences (status);

create index if not exists idx_task_occurrences_updated_at
    on public.task_occurrences (updated_at);

create table if not exists public.app_settings (
    id text primary key default 'default',
    default_view text not null default 'todo',
    week_start_day smallint not null default 1,
    default_category_id text references public.categories(id) on delete set null,
    reminder_enabled boolean not null default false,
    theme_mode text not null default 'system',
    created_at timestamptz not null default timezone('utc', now()),
    updated_at timestamptz not null default timezone('utc', now())
);

alter table if exists public.app_settings enable row level security;

do $$
begin
    if not exists (
        select 1
        from pg_constraint
        where conname = 'app_settings_week_start_day_check'
    ) then
        alter table public.app_settings
            add constraint app_settings_week_start_day_check
            check (week_start_day between 0 and 6);
    end if;

    if not exists (
        select 1
        from pg_constraint
        where conname = 'app_settings_default_view_check'
    ) then
        alter table public.app_settings
            add constraint app_settings_default_view_check
            check (default_view in ('todo', 'calendar', 'quadrant', 'stats', 'profile', 'day', 'week', 'month'));
    end if;

    if not exists (
        select 1
        from pg_constraint
        where conname = 'app_settings_theme_mode_check'
    ) then
        alter table public.app_settings
            add constraint app_settings_theme_mode_check
            check (theme_mode in ('system', 'light', 'dark'));
    end if;
end;
$$;

drop trigger if exists app_settings_touch_updated_at_trigger on public.app_settings;
create trigger app_settings_touch_updated_at_trigger
before update on public.app_settings
for each row
execute function public.touch_updated_at();

insert into public.app_settings (id, default_view, week_start_day, default_category_id, reminder_enabled, theme_mode)
values ('default', 'todo', 1, 'work', false, 'system')
on conflict (id) do update
set
    default_view = excluded.default_view,
    week_start_day = excluded.week_start_day,
    default_category_id = excluded.default_category_id,
    reminder_enabled = excluded.reminder_enabled,
    theme_mode = excluded.theme_mode;

drop policy if exists "public_can_read_categories" on public.categories;
create policy "public_can_read_categories"
    on public.categories
    for select
    to anon, authenticated
    using (true);

drop policy if exists "public_can_insert_categories" on public.categories;
create policy "public_can_insert_categories"
    on public.categories
    for insert
    to anon, authenticated
    with check (true);

drop policy if exists "public_can_update_categories" on public.categories;
create policy "public_can_update_categories"
    on public.categories
    for update
    to anon, authenticated
    using (true)
    with check (true);

drop policy if exists "public_can_delete_categories" on public.categories;
create policy "public_can_delete_categories"
    on public.categories
    for delete
    to anon, authenticated
    using (true);

drop policy if exists "public_can_read_tasks" on public.tasks;
create policy "public_can_read_tasks"
    on public.tasks
    for select
    to anon, authenticated
    using (true);

drop policy if exists "public_can_insert_tasks" on public.tasks;
create policy "public_can_insert_tasks"
    on public.tasks
    for insert
    to anon, authenticated
    with check (true);

drop policy if exists "public_can_update_tasks" on public.tasks;
create policy "public_can_update_tasks"
    on public.tasks
    for update
    to anon, authenticated
    using (true)
    with check (true);

drop policy if exists "public_can_delete_tasks" on public.tasks;
create policy "public_can_delete_tasks"
    on public.tasks
    for delete
    to anon, authenticated
    using (true);

drop policy if exists "public_can_read_recurrence_rules" on public.recurrence_rules;
create policy "public_can_read_recurrence_rules"
    on public.recurrence_rules
    for select
    to anon, authenticated
    using (true);

drop policy if exists "public_can_insert_recurrence_rules" on public.recurrence_rules;
create policy "public_can_insert_recurrence_rules"
    on public.recurrence_rules
    for insert
    to anon, authenticated
    with check (true);

drop policy if exists "public_can_update_recurrence_rules" on public.recurrence_rules;
create policy "public_can_update_recurrence_rules"
    on public.recurrence_rules
    for update
    to anon, authenticated
    using (true)
    with check (true);

drop policy if exists "public_can_delete_recurrence_rules" on public.recurrence_rules;
create policy "public_can_delete_recurrence_rules"
    on public.recurrence_rules
    for delete
    to anon, authenticated
    using (true);

drop policy if exists "public_can_read_task_occurrences" on public.task_occurrences;
create policy "public_can_read_task_occurrences"
    on public.task_occurrences
    for select
    to anon, authenticated
    using (true);

drop policy if exists "public_can_insert_task_occurrences" on public.task_occurrences;
create policy "public_can_insert_task_occurrences"
    on public.task_occurrences
    for insert
    to anon, authenticated
    with check (true);

drop policy if exists "public_can_update_task_occurrences" on public.task_occurrences;
create policy "public_can_update_task_occurrences"
    on public.task_occurrences
    for update
    to anon, authenticated
    using (true)
    with check (true);

drop policy if exists "public_can_delete_task_occurrences" on public.task_occurrences;
create policy "public_can_delete_task_occurrences"
    on public.task_occurrences
    for delete
    to anon, authenticated
    using (true);

drop policy if exists "public_can_read_app_settings" on public.app_settings;
create policy "public_can_read_app_settings"
    on public.app_settings
    for select
    to anon, authenticated
    using (true);

drop policy if exists "public_can_insert_app_settings" on public.app_settings;
create policy "public_can_insert_app_settings"
    on public.app_settings
    for insert
    to anon, authenticated
    with check (true);

drop policy if exists "public_can_update_app_settings" on public.app_settings;
create policy "public_can_update_app_settings"
    on public.app_settings
    for update
    to anon, authenticated
    using (true)
    with check (true);

grant select, insert, update, delete on public.categories to anon, authenticated;
grant select, insert, update, delete on public.tasks to anon, authenticated;
grant select, insert, update, delete on public.recurrence_rules to anon, authenticated;
grant select, insert, update, delete on public.task_occurrences to anon, authenticated;
grant select, insert, update on public.app_settings to anon, authenticated;
