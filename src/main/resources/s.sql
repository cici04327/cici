create table IF NOT EXISTS users
(
    id       varchar(50) not null,
    username varchar(20) not null,
    password varchar(20) not null,
    phoneNumber     varchar(20) not null,
    email     varchar(50) not null,
    primary key (id)
);