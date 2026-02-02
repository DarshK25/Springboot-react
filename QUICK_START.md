# ⚡ Quick Start Guide

Get the application running in **5 minutes**!

---

## Prerequisites Check
```bash
java --version    # Should be 17+
node --version    # Should be 16+
mvn --version     # Should be 3.6+
```

---

## Step 1: Start Backend (2 minutes)

```bash
# Navigate to backend
cd backend/demo

# Build and run
mvn spring-boot:run
```

**Wait for**:
```
====================================
Backend API is running!
Swagger UI: http://localhost:9090/swagger-ui.html
H2 Console: http://localhost:9090/h2-console
====================================
```

✅ **Backend is ready!**

---

## Step 2: Start Frontend (2 minutes)

**Open a new terminal:**

```bash
# Navigate to frontend
cd frontend

# Install dependencies (first time only)
npm install

# Start dev server
npm run dev
```

**Wait for**:
```
VITE v5.0.8  ready in 500 ms

➜  Local:   http://localhost:3000/
➜  Network: use --host to expose
```

✅ **Frontend is ready!**

---

## Step 3: Test the Application (1 minute)

### 1. Open Browser
Navigate to: **http://localhost:3000**

### 2. Create Account
- Click "Sign up"
- Name: `Test User`
- Email: `test@example.com`
- Password: `password123`
- Click "Sign Up"

✅ You'll be automatically logged in!

### 3. Create a Task
- Click "+ Create Task"
- Title: `My First Task`
- Description: `Testing the task management system`
- Priority: Select `HIGH`
- Status: Select `IN_PROGRESS`
- Click "Create"

✅ Your task appears as a card!

### 4. Edit & Delete
- Click "Edit" on the task
- Change status to `COMPLETED`
- Click "Update"
- Notice the badge turns green ✅
- Click "Delete" to remove it

---

## Quick API Test (Optional)

### Using Swagger UI:

1. Open: **http://localhost:9090/swagger-ui.html**
2. Expand `POST /api/v1/auth/register`
3. Click "Try it out"
4. Use this JSON:
```json
{
  "name": "API User",
  "email": "api@example.com",
  "password": "test123"
}
```
5. Click "Execute"
6. Copy the `token` from response
7. Click "Authorize" (top-right)
8. Enter: `Bearer <your-token>`
9. Now test `GET /api/v1/tasks`

---

## Common Issues

### Backend won't start:
```bash
# Port 9090 in use? Try:
lsof -ti:9090 | xargs kill -9  # macOS/Linux
netstat -ano | findstr :9090   # Windows

# Or change port in application.properties:
server.port=9091
```

### Frontend won't start:
```bash
# Clear cache and reinstall:
rm -rf node_modules package-lock.json
npm install
npm run dev
```

### CORS Error:
- Make sure backend is running
- Check `cors.allowed-origins` includes `http://localhost:3000`

---

## What's Next?

- ✅ Read full [README.md](./README.md) for detailed docs
- ✅ Check [SCALABILITY.md](./SCALABILITY.md) for architecture
- ✅ Explore the Swagger UI for all API endpoints
- ✅ Modify the code and see changes in real-time!

---

## Stopping the Application

**Frontend:**
```bash
# Press Ctrl+C in the frontend terminal
```

**Backend:**
```bash
# Press Ctrl+C in the backend terminal
```

---

## Need Help?

- Check logs in the terminal
- Visit http://localhost:8080/h2-console to inspect database
- Review API responses in browser DevTools (F12)

**Enjoy building! 🚀**
