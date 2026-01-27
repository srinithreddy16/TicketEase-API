# Finding PostgreSQL Installation

## Method 1: Find PostgreSQL Installation Path

### Using PowerShell:
```powershell
# Find PostgreSQL service
Get-Service | Where-Object {$_.Name -like "*postgres*"}

# Find PostgreSQL installation
Get-ChildItem "C:\Program Files\PostgreSQL" -ErrorAction SilentlyContinue
Get-ChildItem "C:\Program Files (x86)\PostgreSQL" -ErrorAction SilentlyContinue
```

### Common PostgreSQL Installation Paths:
- `C:\Program Files\PostgreSQL\15\bin\psql.exe`
- `C:\Program Files\PostgreSQL\14\bin\psql.exe`
- `C:\Program Files\PostgreSQL\16\bin\psql.exe`
- `C:\Program Files\PostgreSQL\13\bin\psql.exe`

## Method 2: Use pgAdmin (Easier - GUI)

1. Open **pgAdmin** from Start Menu
2. Connect to your PostgreSQL server
3. Right-click on **Login/Group Roles** → **postgres** → **Properties**
4. Go to **Definition** tab
5. Enter your password
6. Click **Save**

## Method 3: Use SQL Shell (psql) from Start Menu

1. Search for "SQL Shell (psql)" in Start Menu
2. Open it
3. Press Enter for each prompt (Server, Database, Port, Username)
4. When asked for password, press Enter
5. Once connected, run:
   ```sql
   ALTER USER postgres PASSWORD 'yourpassword123';
   ```
6. Type `\q` to exit
