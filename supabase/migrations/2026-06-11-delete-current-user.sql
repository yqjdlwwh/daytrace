-- Permanently delete the authenticated user and all DayTrace data.
-- Run this migration in Supabase before enabling account deletion in the app.

create or replace function public.delete_current_user()
returns void
language plpgsql
security definer
set search_path = ''
as $$
declare
    current_user_id uuid := auth.uid();
begin
    if current_user_id is null then
        raise exception 'Authentication required';
    end if;

    delete from public.task_occurrences where user_id = current_user_id;
    delete from public.recurrence_rules where user_id = current_user_id;
    delete from public.tasks where user_id = current_user_id;
    delete from public.categories where user_id = current_user_id;
    delete from public.app_settings where user_id = current_user_id;
    delete from auth.users where id = current_user_id;
end;
$$;

revoke all on function public.delete_current_user() from public;
revoke all on function public.delete_current_user() from anon;
grant execute on function public.delete_current_user() to authenticated;
