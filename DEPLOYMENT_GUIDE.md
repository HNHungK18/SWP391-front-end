# Project Monitoring - Azure Deployment Guide

## Overview

The Project Monitoring backend and database have been deployed to **Azure cloud** for public access (no localhost).

### What's Running

| Component | Location | URL |
|-----------|----------|-----|
| **Backend API** | Azure App Service | https://ProjectMonitoringSWP391-dtfhdqdvd4fug6c3.centralindia-01.azurewebsites.net |
| **API Documentation (Swagger)** | - | https://ProjectMonitoringSWP391-dtfhdqdvd4fug6c3.centralindia-01.azurewebsites.net/swagger |
| **Database** | Azure SQL (Central India) | test169.database.windows.net |

Note: Opening the backend root URL may show a Spring Boot Whitelabel 404 page because this app does not define a `/` endpoint. Use `/swagger` for API docs.

---

## Architecture

```
┌──────────────────────────────────────┐
│      Frontend (React)                │
│    (localhost:3000 or deployed)      │
└──────────────────┬───────────────────┘
                   │ HTTP/HTTPS
┌──────────────────▼───────────────────┐
│    Azure App Service (Java 17)       │
│  ProjectMonitoringSWP391-*           │
│  Spring Boot JAR (embedded Tomcat)   │
└──────────────────┬───────────────────┘
                   │ Entra Passwordless
┌──────────────────▼───────────────────┐
│    Azure SQL Database                │
│  ProjectMonitoringSWP391 (SQL Server)│
│  test169.database.windows.net        │
└──────────────────────────────────────┘
```

### Key Details

- **Authentication**: Database uses **Microsoft Entra ID (Azure AD) passwordless authentication**
  - No SQL username/password stored in code
  - App Service uses **managed identity** to auto-authenticate
  - More secure than traditional SQL credentials

- **Configuration**: Environment variables in App Service (no hardcoded secrets)
  - `SPRING_PROFILES_ACTIVE=prod`
  - `AZURE_SQL_URL` (JDBC connection string with Entra auth)
  - `CORS_ALLOWED_ORIGINS` (frontend URL for cross-origin requests)

---

## Access & Usage

### 1. View Live API

Open in browser:
```
https://ProjectMonitoringSWP391-dtfhdqdvd4fug6c3.centralindia-01.azurewebsites.net/swagger
```

This shows all available endpoints with test capability.

If you open only the base URL (`https://ProjectMonitoringSWP391-dtfhdqdvd4fug6c3.centralindia-01.azurewebsites.net`) and see "Whitelabel Error Page" with status 404, that is expected behavior for this project.

### 2. Monitor App Health

**Azure Portal:**
1. Go to https://portal.azure.com
2. Search: **ProjectMonitoringSWP391-dtfhdqdvd4fug6c3**
3. Open Resource

**View Logs (if app crashes):**
- Left menu → **Monitoring** → **Log stream**
- Shows real-time startup and runtime errors

**Check Status:**
- Top toolbar → **Restart** (to restart the app if needed)

### 3. Access Database

**Via Azure Data Studio or SSMS:**
- Server: `test169.database.windows.net`
- Database: `ProjectMonitoringSWP391`
- Authentication: **Azure Active Directory**
- User: Your Microsoft account (benvu123456@gmail.com)

---

## Configuration (App Service Settings)

If you need to change environment variables:

1. Azure Portal → App Service → **Configuration**
2. Under "Application settings", you'll see:
   - `SPRING_PROFILES_ACTIVE` = `prod`
   - `AZURE_SQL_URL` = connection string with Entra auth
   - `CORS_ALLOWED_ORIGINS` = allowed frontend domains
3. Edit as needed → **Save** (app auto-restarts)

**⚠️ Do NOT add SQL username/password.** Entra passwordless handles auth automatically.

---

## Redeploying Updated Code

If you've updated the backend source code and want to deploy:

### Option 1: Local Build + Manual Upload (Simple)

```bash
cd back-end/project-monitoring
./mvnw clean package -DskipTests
```

Then upload the JAR:
1. Azure Portal → App Service → **Development Tools** → **Advanced Tools** → Kudu
2. Click **Bash** (top menu)
3. Navigate: `cd /home/site/wwwroot`
4. Use **Upload** button to upload:
   `target/project-monitoring-0.0.1-SNAPSHOT.jar`
5. Back to Portal → **Restart**

### Option 2: CLI Deployment (Fastest)

```powershell
cd back-end/project-monitoring
./mvnw clean package -DskipTests
az webapp deploy `
  --resource-group swp `
  --name ProjectMonitoringSWP391-dtfhdqdvd4fug6c3 `
  --src-path target/project-monitoring-0.0.1-SNAPSHOT.jar `
  --type jar
```

---

## Local Development (Still Works!)

Your local setup is **unchanged**. Continue development locally:

```bash
# Terminal 1: SQL Server on localhost
# (if running SQL Server locally)

# Terminal 2: Backend
cd back-end/project-monitoring
./mvnw spring-boot:run

# Terminal 3: Frontend
cd front-end
npm start
```

Local app still uses `localhost:8080` for backend, `localhost:3000` for frontend.

To switch to **cloud backend** for testing:
- Edit [front-end/src/api/Axios.jsx](../front-end/src/api/Axios.jsx)
- Change base URL to: `https://ProjectMonitoringSWP391-dtfhdqdvd4fug6c3.centralindia-01.azurewebsites.net`

---

## Important Files & Configurations

| File | Purpose | Notes |
|------|---------|-------|
| `back-end/project-monitoring/src/main/resources/application.properties` | Local dev config | Uses localhost, SQL Server local |
| `back-end/project-monitoring/src/main/resources/application-prod.properties` | Cloud prod config | Uses environment variables, Entra auth |
| `back-end/project-monitoring/pom.xml` | Maven dependencies | Includes `azure-identity` for Entra support |

---

## Troubleshooting

### API returns 500 / "Gateway Timeout"

1. Check Azure Portal **Log stream**
2. Look for errors related to:
   - Database connection
   - Entra authentication timeout
   - Missing environment variables
3. Common fix: Wait 5 minutes (Entra identity propagation), then restart

### Database Connection Fails

- Verify App Service **Managed Identity** is enabled:
  - Portal → App Service → **Identity** → System assigned = **On**

- Verify database **Entra admin** is set:
  - Portal → SQL server test169 → **Microsoft Entra ID** → Admin should be set

- Verify database **user exists with correct role**:
  ```sql
  SELECT name, type_desc, authentication_type_desc
  FROM sys.database_principals
  WHERE name = 'ProjectMonitoringSWP391-dtfhdqdvd4fug6c3_db';
  ```

### Login Returns 500 in Swagger

If `/api/auth/login` returns 500 but the database is reachable, verify the `dbo.[User]` column names match backend expectations.

Backend expects these columns:
- `UserId`
- `Email`
- `Password`
- `FullName`
- `Role`
- `Status`

Check columns:
```sql
SELECT c.name
FROM sys.columns c
WHERE c.object_id = OBJECT_ID('dbo.[User]')
ORDER BY c.column_id;
```

If your cloud DB has `PasswordHash` instead of `Password`, rename it:
```sql
EXEC sp_rename 'dbo.[User].[PasswordHash]', 'Password', 'COLUMN';
```

Then restart App Service and test login again.

### App Service Startup Timeout / ContainerTimeout

Azure App Service may show repeated `ContainerTimeout` during cold start while the Java app warms up.

Recommended checks:
1. Confirm Startup Command points to the uploaded JAR path.
2. Confirm JAR exists in `/home/site/wwwroot`.
3. Wait for warm-up to complete (can take 60-120 seconds).
4. Use **Log stream** and look for successful startup before testing endpoints.

### CORS Errors from Frontend

Frontend is blocked by CORS. Fix:

1. Azure Portal → App Service → Configuration
2. Find `CORS_ALLOWED_ORIGINS`
3. Add your frontend domain (e.g., `https://my-frontend.azurewebsites.net`)
4. Save → Restart

---

## Team Responsibilities

- **Backend Updates**: Rebuild JAR locally, redeploy via Kudu/CLI
- **Database Changes**: Use Azure Data Studio with Entra auth
- **Frontend Changes**: Deploy separately (or keep using localhost:3000)
- **Monitoring**: Check App Service log stream if issues arise

---

## Post-Deploy Smoke Test (2 Minutes)

Run this checklist after every backend deployment:

1. Open Swagger:
  - `https://ProjectMonitoringSWP391-dtfhdqdvd4fug6c3.centralindia-01.azurewebsites.net/swagger`
2. Verify API docs JSON:
  - `https://ProjectMonitoringSWP391-dtfhdqdvd4fug6c3.centralindia-01.azurewebsites.net/api-docs`
3. Test login endpoint in Swagger:
  - `POST /api/auth/login` with a known active user
4. Validate authenticated endpoint:
  - Call `GET /api/auth/me` after login (same session)
5. If any step fails:
  - Check **Log stream** immediately
  - Check environment variables in App Service
  - Check `dbo.[User]` schema in Azure SQL

---

## Useful Links

- **Azure Portal**: https://portal.azure.com
- **API Documentation**: https://ProjectMonitoringSWP391-dtfhdqdvd4fug6c3.centralindia-01.azurewebsites.net/swagger
- **App Service Resource**: Search "ProjectMonitoringSWP391" in Portal
- **SQL Server (test169)**: In Portal, search for "test169"

---

## Contact / Questions

If the app goes down or you need changes, check:
1. **Log stream** for errors
2. **Configuration** for missing env vars
3. **Managed Identity** status in App Service
4. **Entra admin on SQL** is still set

