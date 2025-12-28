# ⚡ RENDER DEPLOYMENT - QUICK START (5 MINUTES)

## 🎯 Super Fast Deployment Guide

### **STEP 1: Push to GitHub (2 minutes)**

```bash
git add .
git commit -m "Ready for Render deployment"
git push origin main
```

### **STEP 2: Create Render Account (1 minute)**

1. Go to https://render.com
2. Click "Get Started for Free"
3. Sign up with GitHub
4. Authorize Render

### **STEP 3: Deploy Services (2 minutes setup, 15 minutes build)**

#### **A. Create Database**
1. Click "New +" → "PostgreSQL"
2. Name: `sensesafe-db`
3. Plan: **Free**
4. Click "Create Database"
5. **COPY the Internal Database URL** ⚠️

#### **B. Deploy ML Service**
1. Click "New +" → "Web Service"
2. Connect your GitHub repo
3. Settings:
   - Name: `sensesafe-ml-service`
   - Root Directory: `backend/ml-service`
   - Build: `pip install -r requirements.txt`
   - Start: `python app.py`
   - Plan: **Free**
4. Environment Variables:
   - `PORT` = `5000`
5. Click "Create Web Service"
6. **COPY the service URL** ⚠️

#### **C. Deploy Backend**
1. Click "New +" → "Web Service"
2. Connect your GitHub repo
3. Settings:
   - Name: `sensesafe-backend`
   - Root Directory: `backend`
   - Build: `mvn clean package -DskipTests`
   - Start: `java -Dserver.port=$PORT -jar target/sensesafe-backend-0.0.1-SNAPSHOT.jar`
   - Plan: **Free**
4. Environment Variables:
   - `DATABASE_URL` = [Paste from Step A]
   - `SPRING_PROFILES_ACTIVE` = `prod`
   - `JWT_SECRET` = `your-random-secret-key-make-it-long-and-secure`
   - `ML_SERVICE_URL` = [Paste from Step B]
   - `PORT` = `8080`
5. Click "Create Web Service"
6. **COPY the service URL** ⚠️

#### **D. Deploy Frontend**
1. Click "New +" → "Web Service"
2. Connect your GitHub repo
3. Settings:
   - Name: `sensesafe-frontend`
   - Root Directory: (leave empty)
   - Build: `npm install && npm run build`
   - Start: `npm run preview -- --host 0.0.0.0 --port $PORT`
   - Plan: **Free**
4. Environment Variables:
   - `VITE_API_URL` = `https://sensesafe-backend.onrender.com/api`
   - `VITE_WS_URL` = `wss://sensesafe-backend.onrender.com`
   - `NODE_VERSION` = `18`
5. Click "Create Web Service"

### **STEP 4: Wait for Deployment (10-15 minutes)**

- ML Service: ~5 minutes ✅
- Backend: ~10-15 minutes ⏰ (slowest)
- Frontend: ~5 minutes ✅

### **STEP 5: Test Your App**

Open: `https://sensesafe-frontend.onrender.com`

**Done!** 🎉

---

## ⚠️ IMPORTANT NOTES

### **Free Tier Limitations:**
- Services sleep after 15 minutes of inactivity
- First request after sleep takes 50+ seconds to wake up
- PostgreSQL database expires after 90 days
- Good for: Testing, demos, portfolios
- Not for: Production with real users

### **If Something Fails:**
1. Check the **Logs** tab in Render dashboard
2. Look for error messages
3. Common issues:
   - Wrong DATABASE_URL format
   - Missing environment variables
   - Build timeout (wait longer)

### **Keep Services Awake (Optional):**
Use UptimeRobot (free) to ping your services every 14 minutes:
- https://uptimerobot.com
- Add monitors for all 3 service URLs
- Prevents services from sleeping

---

## 📋 Environment Variables Cheat Sheet

### **Backend:**
```
DATABASE_URL = [From PostgreSQL service]
SPRING_PROFILES_ACTIVE = prod
JWT_SECRET = [Your random secret]
ML_SERVICE_URL = https://sensesafe-ml-service.onrender.com
PORT = 8080
```

### **ML Service:**
```
PORT = 5000
```

### **Frontend:**
```
VITE_API_URL = https://sensesafe-backend.onrender.com/api
VITE_WS_URL = wss://sensesafe-backend.onrender.com
NODE_VERSION = 18
```

---

## 🔗 Your Live URLs

After deployment, you'll have:

- **Frontend**: https://sensesafe-frontend.onrender.com
- **Backend**: https://sensesafe-backend.onrender.com
- **ML Service**: https://sensesafe-ml-service.onrender.com

**Share the frontend URL with anyone!** 🌍

---

## 💡 Pro Tips

1. **First deployment is slowest** - Subsequent deploys are faster
2. **Watch the logs** - They show what's happening
3. **Test each service** - Use /health endpoints
4. **Update CORS** - Add frontend URL to backend CORS settings
5. **Backup database** - Export data before 90-day expiry

---

## 🆘 Quick Troubleshooting

**Backend won't start?**
- Check DATABASE_URL is correct (Internal URL, not External)
- Make sure all environment variables are set
- Wait longer (Java builds are slow)

**Frontend can't connect to backend?**
- Check VITE_API_URL is correct
- Make sure backend is running (check logs)
- Update CORS settings in backend

**ML Service errors?**
- Check requirements.txt exists
- Make sure Python version is 3.11
- Check logs for missing dependencies

---

**Need detailed help? See RENDER_DEPLOYMENT_GUIDE.md** 📖
