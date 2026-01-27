# How to Set PostgreSQL Password

## Quick Steps:

1. **Open Command Prompt or PowerShell**

2. **Connect to PostgreSQL:**
   ```powershell
   psql -U postgres
   ```
   
   If that doesn't work, try:
   ```powershell
   psql -U postgres -d postgres
   ```

3. **Set the password:**
   ```sql
   ALTER USER postgres PASSWORD 'yourpassword123';
   ```
   (Replace `yourpassword123` with your chosen password)

4. **Exit:**
   ```sql
   \q
   ```

5. **Update the config files** with your new password:
   - `src/main/resources/application.yml`
   - `src/main/resources/application.properties`

## Alternative: Using pgAdmin

1. Open pgAdmin
2. Connect to PostgreSQL server
3. Right-click on **Login/Group Roles** → **postgres** → **Properties**
4. Go to **Definition** tab
5. Enter password
6. Click **Save**

## After Setting Password

Update these files with your password:
- `application.yml` - line 8: `password: yourpassword123`
- `application.properties` - line 9: `spring.datasource.password=yourpassword123`
