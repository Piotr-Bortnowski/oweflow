create table users (
    id            bigint generated always as identity primary key,
    email         varchar(254) not null,
    password_hash varchar(255) not null,
    display_name  varchar(100) not null,
    created_at    timestamptz  not null default now()
);

-- Emails are unique regardless of letter case.
create unique index users_email_lower_key on users (lower(email));
