# E-Clinic Health Care

University desktop demo built with Java Swing and MySQL. Patients can request appointments, doctors manage consultations and administrators approve doctors. Use synthetic records only. This project is unsuitable for clinical use.

## Build and test

Use JDK 17 or later and PowerShell 7 from the repository root. The MySQL Connector/J driver is in lib/.

~~~powershell
New-Item -ItemType Directory -Force out | Out-Null
$sources = Get-ChildItem src/*.java,tests/*.java | Select-Object -ExpandProperty FullName
javac -proc:none -encoding UTF-8 -cp 'lib/*' -d out $sources
java -ea -cp 'out;lib/*' PasswordsTest
~~~

For the optional rollback and repeat migration test, place [H2 2.3.232](https://repo.maven.apache.org/maven2/com/h2database/h2/2.3.232/h2-2.3.232.jar) one directory above the repository. Run in a separate PowerShell session.

~~~powershell
$env:CLINIC_DB_URL='jdbc:h2:mem:clinic;MODE=MySQL;DB_CLOSE_DELAY=-1'
$env:CLINIC_DB_USER='fixture'
$env:CLINIC_DB_PASSWORD=[guid]::NewGuid().ToString()
java -ea -cp 'out;lib/*;../h2-2.3.232.jar' AccountSetupTest
~~~

## Local MySQL setup

For a fresh demo, import database.sql into an empty disposable schema only. The dump may replace existing tables. Seed accounts have disabled passwords. For an existing database skip the import and follow the migration steps below.

Use a dedicated local MySQL user with SELECT, INSERT, UPDATE and DELETE privileges limited to the demo schema. Adjust the URL to match your schema. Run from a private terminal and close the session when done.

~~~powershell
$env:CLINIC_DB_URL='jdbc:mysql://localhost:3306/clinic'
$env:CLINIC_DB_USER=Read-Host 'Database user'
$env:CLINIC_DB_PASSWORD=Read-Host 'Database password' -MaskInput
~~~

### Existing database only

Stop all clients and back up the database. With a schema administrator, widen these legacy fields first. MySQL commits schema changes separately.

~~~sql
ALTER TABLE admin_login MODIFY password VARCHAR(255) DEFAULT NULL;
ALTER TABLE doc_signup MODIFY Password VARCHAR(255) NOT NULL;
~~~

Ensure pat_signup.password also holds 255 characters and all three tables use InnoDB. Run this once before launching the updated client.

~~~powershell
java -cp 'out;lib/*' AccountSetup migrate
~~~

Migration converts legacy passwords to salted PBKDF2-HMAC-SHA256 records in one transaction. Empty or null entries stay disabled. Values starting with pbkdf2- are reserved and skipped. Reset any invalid or skipped legacy credentials manually. Keep backups private.

## Start the demo

Find the administrator with `SELECT id, username FROM admin_login;` and substitute the correct ID below. Use an interactive terminal and choose a unique demo password of at least ten characters. The reset utility also accepts DOCTOR with a numeric ID or PATIENT with an email address.

~~~powershell
java -cp 'out;lib/*' AccountSetup reset ADMIN 1
java -cp 'out;lib/*' FrontFrame
~~~

Reset any other seeded accounts you need. Never reuse demo credentials for real services. Anyone with database write access can reset accounts, so keep the database isolated.
