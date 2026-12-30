create table incidents (
    id         bigint generated always as identity primary key,
    title      varchar(200) not null,
    description text        not null,
    type       varchar(30)  not null,
    severity   varchar(20)  not null,
    status     varchar(20)  not null,
    created_at timestamptz  not null,
    updated_at timestamptz  not null
);