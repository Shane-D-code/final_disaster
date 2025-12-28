# 🚀 Complete Render Deployment Guide - SenseSafe Disaster Management System

## 📋 Table of Contents
1. [Prerequisites](#prerequisites)
2. [Step-by-Step Deployment](#step-by-step-deployment)
3. [Configuration](#configuration)
4. [Testing](#testing)
5. [Troubleshooting](#troubleshooting)

---

## ✅ Prerequisites

Before starting, make sure you have:

1. **GitHub Account** - Your code must be on GitHub
2. **Render Account** - Sign up at https://render.com (FREE, no credit card needed)
3. **Code Pushed to GitHub** - All your code in a GitHub repository

---

## 🚀 STEP-BY-STEP DEPLOYMENT

### **STEP 1: Push Your Code to GitHub**

```bash
# Initialize git (if not already done)
git init

# Add all files
git add .

# Commit
git commit -m "Prepare for Render deployment"

# Add remote (replace with your GitHub repo URL)
git remote add origin https://github.com/YOUR_USERNAME/YOUR_REPO_NAME.git

# Push to GitHub
git push -u origin main
```

---

### **STEP 2: Sign Up for Render**

1. Go to https://render.com
2. Click **"Get Started for Free"**
3. Sign up with GitHub (recommended) or email
4. Authorize Render to access your GitHub repositories

---

### **STEP 3: Create PostgreSQL Database**

1. **From Render Dashboard:**
   - Click **"New +"** button (top right)
   - Select **"PostgreSQL"**

2. **Configure Database:**
   - **Name**: `sensesafe-db`
   - **Database**: `sensesafe`
   - **User**: `sensesafe` (auto-generated)
   - **Region**: Choose closest to you
   - **Plan**: **Free** (select this!)

3. **Create Database:**
   - Click **"Create Database"**
   - Wait 1-2 minutes for provisioning
   - ⚠️ **IMPORTANT**: Copy the **Internal Database URL** (you'll need this)

4. **Save Connection Details:**
   - Go to database page
   - Copy **Internal Database URL** (looks like: `postgresql://user:pass@host/db`)
   - Keep this tab open!

---

### **STEP 4: Deploy ML Service (Python Flask)**

1. **From Render Dashboard:**
   - Click **"New +"** → **"Web Service"**

2. **Connect Repository:**
   - Select **"Build and deploy from a Git repository"**
   - Click **"Connect"** next to your GitHub repository
   - If not listed, click **"Configure account"** to grant access

3. **Configure ML Service:**
   ```
   Name: sensesafe-ml-service
   Region: Same as database
   Branch: main
   Root Directory: backend/ml-service
   Runtime: Python 3
   Build Command: pip install -r requirements.txt
   Start Command: python app.py
   Plan: Free
   ```

4. **Environment Variables:**
   Click **"Advanced"** → **"Add Environment Variable"**
   
   Add these:
   ```
   PORT = 5000
   PYTHON_VERSION = 3.11.0
   ```

5. **Create Web Service:**
   - Click **"Create Web Service"**
   - Wait 5-10 minutes for first deployment
   - Watch the logs for any errors

6. **Get ML Service URL:**
   - Once deployed, copy the URL (e.g., `https://sensesafe-ml-service.onrender.com`)
   - You'll need this for the backend!

---

### **STEP 5: Deploy Backend (Spring Boot)**

1. **From Render Dashboard:**
   - Click **"New +"** → **"Web Service"**

2. **Connect Repository:**
   - Select your repository again

3. **Configure Backend:**
   ```
   Name: sensesafe-backend
   Region: Same as database and ML service
   Branch: main
   Root Directory: backend
   Runtime: Java
   Build Command: mvn clean package -DskipTests
   Start Command: java -Dserver.port=$PORT -jar target/sensesafe-backend-0.0.1-SNAPSHOT.jar
   Plan: Free
   ```

4. **Environment Variables:**
   Click **"Advanced"** → **"Add Environment Variable"**
   
   Add these (IMPORTANT - Replace with your actual values):
   ```
   DATABASE_URL = [Paste Internal Database URL from Step 3]
   
   SPRING_PROFILES_ACTIVE = prod
   
   JWT_SECRET = your-super-secret-jwt-key-change-this-to-something-random-and-long
   
   ML_SERVICE_URL = https://sensesafe-ml-service.onrender.com
   
   PORT = 8080
   
   MAIL_HOST = smtp.gmail.com
   MAIL_PORT = 587
   MAIL_USERNAME = your-email@gmail.com
   MAIL_PASSWORD = your-app-password
   ```

   **Note about EMAIL:**
   - If you don't have email configured, leave MAIL_USERNAME and MAIL_PASSWORD empty
   - Email features won't work but the app will still run
   - To enable email: Use Gmail App Password (not your regular password)

5. **Create Web Service:**
   - Click **"Create Web Service"**
   - ⏰ **This will take 10-15 minutes** (Java build is slow)
   - Watch the logs - you should see Maven downloading dependencies

6. **Wait for Success:**
   - Look for: `Started SenseSafeApplication in X.XXX seconds`
   - Copy the backend URL (e.g., `https://sensesafe-backend.onrender.com`)

---

### **STEP 6: Deploy Frontend (React/Vite)**

1. **From Render Dashboard:**
   - Click **"New +"** → **"Web Service"**

2. **Connect Repository:**
   - Select your repository again

3. **Configure Frontend:**
   ```
   Name: sensesafe-frontend
   Region: Same as other services
   Branch: main
   Root Directory: (leave empty - root of repo)
   Runtime: Node
   Build Command: npm install && npm run build
   Start Command: npm run preview -- --host 0.0.0.0 --port $PORT
   Plan: Free
   ```

4. **Environment Variables:**
   Click **"Advanced"** → **"Add Environment Variable"**
   
   Add these (Replace with YOUR backend URL from Step 5):
   ```
   VITE_API_URL = https://sensesafe-backend.onrender.com/api
   
   VITE_WS_URL = wss://sensesafe-backend.onrender.com
   
   NODE_VERSION = 18
   ```

5. **Create Web Service:**
   - Click **"Create Web Service"**
   - Wait 5-10 minutes for deployment
   - Watch for successful build

6. **Get Frontend URL:**
   - Once deployed, you'll get a URL like: `https://sensesafe-frontend.onrender.com`
   - **This is your live application!** 🎉

---

### **STEP 7: Update Backend CORS Settings**

Your backend needs to allow requests from your frontend domain.

1. **Go to Backend Service** on Render
2. **Add Environment Variable:**
   ```
   CORS_ORIGINS = https://sensesafe-frontend.onrender.com
   ```
3. **Save Changes** - Backend will automatically redeploy

---

## 🧪 STEP 8: Test Your Deployment

### **Test ML Service:**
```bash
curl https://sensesafe-ml-service.onrender.com/health
```
Expected response:
```json
{
  "status": "healthy",
  "service": "SenseSafe ML Service",
  "models_loaded": true
}
```

### **Test Backend:**
```bash
curl https://sensesafe-backend.onrender.com/api/health
```

### **Test Frontend:**
Open in browser:
```
https://sensesafe-frontend.onrender.com
```

You should see your disaster management system homepage!

---

## ⚙️ CONFIGURATION SUMMARY

### **All Services Overview:**

| Service | URL | Status |
|---------|-----|--------|
| Frontend | https://sensesafe-frontend.onrender.com | Check in browser |
| Backend | https://sensesafe-backend.onrender.com | Check /api/health |
| ML Service | https://sensesafe-ml-service.onrender.com | Check /health |
| Database | Internal only | Check backend logs |

---

## 🔧 TROUBLESHOOTING

### **Problem: Service Won't Start**

**Check Logs:**
1. Go to service in Render dashboard
2. Click **"Logs"** tab
3. Look for error messages

**Common Issues:**

#### **Backend Issues:**

**Error: "Failed to configure a DataSource"**
- ✅ Check DATABASE_URL is set correctly
- ✅ Make sure it's the **Internal Database URL**
- ✅ Format: `postgresql://user:pass@host:port/dbname`

**Error: "Port already in use"**
- ✅ Make sure Start Command uses `$PORT` variable
- ✅ Should be: `java -Dserver.port=$PORT -jar ...`

**Error: "Could not connect to ML service"**
- ✅ Check ML_SERVICE_URL is correct
- ✅ Make sure ML service is deployed and running
- ✅ Use HTTPS URL (not HTTP)

#### **ML Service Issues:**

**Error: "No module named 'flask'"**
- ✅ Check requirements.txt exists in backend/ml-service/
- ✅ Build command should be: `pip install -r requirements.txt`

**Error: "Port 5000 already in use"**
- ✅ Make sure app.py uses: `port = int(os.environ.get('PORT', 5000))`

#### **Frontend Issues:**

**Error: "Failed to fetch"**
- ✅ Check VITE_API_URL points to correct backend URL
- ✅ Make sure backend is running
- ✅ Check CORS settings in backend

**Error: "Cannot connect to WebSocket"**
- ✅ Check VITE_WS_URL uses `wss://` (not `ws://`)
- ✅ Make sure backend WebSocket is enabled

#### **Database Issues:**

**Error: "Connection refused"**
- ✅ Use **Internal Database URL** (not External)
- ✅ Make sure database is in same region as backend

---

### **Problem: Service Spins Down (Free Tier)**

**Symptoms:**
- First request takes 50+ seconds
- Service shows "Sleeping" status

**Solutions:**
1. **Accept it** - This is normal for free tier
2. **Keep alive service** - Use a service like UptimeRobot to ping every 14 minutes
3. **Upgrade to paid plan** - $7/month for always-on service

---

### **Problem: Database Expires After 90 Days**

**Render Free PostgreSQL expires after 90 days**

**Solutions:**
1. **Before expiry:**
   - Export your data
   - Create new free database
   - Import data
   - Update DATABASE_URL

2. **Upgrade to paid database** - $7/month for persistent database

3. **Use external database:**
   - Supabase (free tier available)
   - ElephantSQL (free tier available)
   - Update DATABASE_URL to point to external database

---

### **Problem: Build Takes Too Long**

**Backend build timeout:**
- Render free tier has 15-minute build timeout
- Java/Maven builds can be slow

**Solutions:**
1. **Wait patiently** - First build is slowest (Maven downloads everything)
2. **Reduce dependencies** - Remove unused dependencies from pom.xml
3. **Use build cache** - Render caches Maven dependencies after first build

---

## 📊 Monitoring Your Services

### **View Logs:**
1. Go to service in Render dashboard
2. Click **"Logs"** tab
3. See real-time logs

### **View Metrics:**
1. Go to service in Render dashboard
2. Click **"Metrics"** tab
3. See CPU, memory, request stats

### **Set Up Alerts:**
1. Go to service settings
2. Add notification email
3. Get alerts when service goes down

---

## 🔄 Updating Your Application

### **Automatic Deployment:**
Render automatically deploys when you push to GitHub!

```bash
# Make changes to your code
git add .
git commit -m "Update feature"
git push origin main

# Render automatically detects push and redeploys!
```

### **Manual Deployment:**
1. Go to service in Render dashboard
2. Click **"Manual Deploy"** → **"Deploy latest commit"**

---

## 💰 Cost Breakdown (Free Tier)

| Service | Cost | Limitations |
|---------|------|-------------|
| PostgreSQL | FREE (90 days) | 1GB storage, then expires |
| Backend | FREE | Spins down after 15 min, 750 hrs/month |
| ML Service | FREE | Spins down after 15 min, 750 hrs/month |
| Frontend | FREE | Spins down after 15 min, 750 hrs/month |
| **TOTAL** | **$0/month** | Good for testing/demos |

### **Upgrade Options:**

To keep services always-on:
- **Web Service**: $7/month per service
- **Database**: $7/month
- **Total for always-on**: ~$28/month

---

## ✅ Success Checklist

- [ ] Code pushed to GitHub
- [ ] Render account created
- [ ] PostgreSQL database created and running
- [ ] ML Service deployed and health check passes
- [ ] Backend deployed and health check passes
- [ ] Frontend deployed and accessible in browser
- [ ] Can register a new user
- [ ] Can login successfully
- [ ] Can create an incident report
- [ ] Real-time map loads
- [ ] Admin login works

---

## 🎉 You're Done!

Your disaster management system is now live on Render!

**Your URLs:**
- **Frontend**: https://sensesafe-frontend.onrender.com
- **Backend API**: https://sensesafe-backend.onrender.com/api
- **ML Service**: https://sensesafe-ml-service.onrender.com

**Share your project:**
- Send the frontend URL to anyone
- They can access your application
- No installation needed!

---

## 📞 Need Help?

**Render Documentation:**
- https://render.com/docs

**Common Issues:**
- Check the Troubleshooting section above
- View service logs in Render dashboard
- Check GitHub Actions for build errors

**Community Support:**
- Render Community Forum
- Stack Overflow (tag: render)

---

## 🚀 Next Steps

1. **Custom Domain** - Add your own domain (e.g., sensesafe.com)
2. **SSL Certificate** - Automatic with Render (already enabled!)
3. **Monitoring** - Set up UptimeRobot to keep services awake
4. **Backup Database** - Export data regularly
5. **Upgrade Plan** - When ready for production, upgrade to paid tier

---

**Congratulations! Your disaster management system is now deployed and accessible worldwide!** 🌍🎉
