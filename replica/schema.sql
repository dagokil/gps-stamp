-- Room (SQLite) schema. Times are epoch milliseconds in UTC; the time zone id is stored beside them.

create table captures (
  id            integer primary key autoincrement,
  file_uri      text    not null unique,            -- MediaStore content URI of the stamped image
  taken_at_utc  integer not null,
  tz_id         text    not null,                   -- e.g. 'Asia/Jakarta', used to print local time
  lat           real,                               -- null when there was no GPS fix
  lng           real,
  altitude_m    real,
  accuracy_m    real,
  heading_deg   real,
  address_text  text,                               -- null if geocoding failed or was offline
  template_id   text    not null default 'classic',
  stamp_options text    not null default '{}',      -- json snapshot of what the stamp showed
  check (lat is null or (lat between -90 and 90)),
  check (lng is null or (lng between -180 and 180))
);
create index idx_captures_taken_at on captures (taken_at_utc desc);

-- One row per device.
create table settings (
  id               integer primary key check (id = 1),
  show_address     integer not null default 1,
  show_latlng      integer not null default 1,
  show_map         integer not null default 0,
  show_altitude    integer not null default 0,
  show_compass     integer not null default 0,
  show_datetime    integer not null default 1,
  clock_24h        integer not null default 1,
  footer_text      text    not null default '',
  default_template text    not null default 'classic',
  grid_on          integer not null default 0,
  timer_seconds    integer not null default 0 check (timer_seconds in (0,3,5,10)),
  logo_uri         text
);
insert into settings (id) values (1);
