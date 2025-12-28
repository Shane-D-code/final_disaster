# 🏗️ Render Deployment Architecture

## 📊 System Architecture on Render

```
┌─────────────────────────────────────────────────────────────────┐
│                         RENDER CLOUD                            │
│                                                                 │
│  ┌──────────────────────────────────────────────────────────┐  │
│  │                    USER'S BROWSER                        │  │
│  │              https://sensesafe-frontend.onrender.com     │  │
│  └────────────────────────┬─────────────────────────────────┘  │
│                           │                                     │
│                           │ HTTPS Requests                      │
│                           ▼                                     │
│  ┌──────────────────────────────────────────────────────────┐  │
│  │         FRONTEND SERVICE (React + Vite)                  │  │
│  │         Name: sensesafe-frontend                         │  │
│  │         Plan: Free                                       │  │
│  │         Port: Dynamic ($PORT)                            │  │
│  │                                                          │  │
│  │  Environment Variables:                                  │  │
│  │  - VITE_API_URL                                         │  │
│  │  - VITE_WS_URL                                          │  │
│  └────────────────────────┬─────────────────────────────────┘  │
│                           │                                     │
│                           │ API Calls                           │
│                           ▼                                     │
│  ┌──────────────────────────────────────────────────────────┐  │
│  │         BACKEND SERVICE (Spring Boot + Java)             │  │
│  │         Name: sensesafe-backend                          │  │
│  │         Plan: Free                                       │  │
│  │         Port: Dynamic ($PORT)                            │  │
│  │                                                          │  │
│  │  Environment Variables:                                  │  │
│  │  - DATABASE_URL ──────────────┐                         │  │
│  │  - JWT_SECRET                 │                         │  │
│  │  - ML_SERVICE_URL ────┐       │                         │  │
│  │  - SPRING_PROFILES_ACTIVE     │                         │  │
│  └───────────────────────┼───────┼──────────────────────────┘  │
│                          │       │                             │
│                          │       │ Database Connection         │
│                          │       ▼                             │
│  ┌───────────────────────┼────────────────────────────────┐   │
│  │                       │  POSTGRESQL DATABASE           │   │
│  │                       │  Name: sensesafe-db            │   │
│  │                       │  Plan: Free (90 days)          │   │
│  │                       │  Storage: 1GB                  │   │
│  │                       │                                │   │
│  │                       │  Tables:                       │   │
│  │                       │  - users                       │   │
│  │                       │  - incidents                   │   │
│  │                       │  - audit_logs                  │   │
│  │                       │  - system_config               │   │
│  │                       └────────────────────────────────┘   │
│  │                                                            │
│  │  ML Predictions                                            │
│  └──────────┼─────────────────────────────────────────────────┘
│             │
│             ▼
│  ┌──────────────────────────────────────────────────────────┐
│  │         ML SERVICE (Python + Flask)                      │
│  │         Name: sensesafe-ml-service                       │
│  │         Plan: Free                                       │
│  │         Port: Dynamic ($PORT)                            │
│  │                                                          │
│  │  Endpoints:                                              │
│  │  - /health                                              │
│  │  - /predict/fraud                                       │
│  │  - /predict/risk                                        │
│  │  - /predict/similarity                                  │
│  │                                                          │
│  │  Models:                                                 │
│  │  - Fraud Detection (RandomForest)                       │
│  │  - Risk Assessment (RandomForest)                       │
│  └──────────────────────────────────────────────────────────┘
│
└─────────────────────────────────────────────────────────────────┘
```

---

## 🔄 Request Flow

### **1. User Visits Website**
```
User Browser
    ↓
https://sensesafe-frontend.onrender.com
    ↓
Render CDN serves React app
    ↓
User sees homepage
```

### **2. User Logs In**
```
User enters credentials
    ↓
Frontend sends POST to /api/auth/login
    ↓
https://sensesafe-backend.onrender.com/api/auth/login
    ↓
Backend validates credentials (checks PostgreSQL)
    ↓
Backend generates JWT token
    ↓
Frontend stores token
    ↓
User logged in
```

### **3. User Reports Incident**
```
User fills incident form
    ↓
Frontend sends POST to /api/incidents
    ↓
Backend receives request
    ↓
Backend calls ML Service for fraud detection
    ↓
https://sensesafe-ml-service.onrender.com/predict/fraud
    ↓
ML Service returns fraud probability
    ↓
Backend calls ML Service for risk assessment
    ↓
https://sensesafe-ml-service.onrender.com/predict/risk
    ↓
ML Service returns risk score
    ↓
Backend saves incident to PostgreSQL
    ↓
Backend returns success to frontend
    ↓
Frontend shows confirmation
```

### **4. Real-Time Updates (WebSocket)**
```
Frontend connects to WebSocket
    ↓
wss://sensesafe-backend.onrender.com
    ↓
Backend maintains WebSocket connection
    ↓
New incident created
    ↓
Backend broadcasts to all connected clients
    ↓
Frontend receives update
    ↓
Map updates in real-time
```

---

## 🌐 Service URLs

| Service | Internal Communication | External Access |
|---------|----------------------|-----------------|
| **Frontend** | N/A | https://sensesafe-frontend.onrender.com |
| **Backend** | Used by Frontend | https://sensesafe-backend.onrender.com |
| **ML Service** | Used by Backend | https://sensesafe-ml-service.onrender.com |
| **Database** | Used by Backend | Internal only (no external access) |

---

## 🔐 Security

### **HTTPS Everywhere**
- ✅ All services use HTTPS automatically
- ✅ SSL certificates provided by Render
- ✅ No configuration needed

### **Database Security**
- ✅ Internal URL only (not exposed to internet)
- ✅ Encrypted connections
- ✅ Automatic backups (paid plans)

### **Environment Variables**
- ✅ Secrets stored securely
- ✅ Not visible in logs
- ✅ Encrypted at rest

### **CORS Protection**
- ✅ Backend only accepts requests from frontend domain
- ✅ Configured via CORS_ORIGINS environment variable

---

## 📊 Resource Allocation (Free Tier)

| Service | RAM | CPU | Storage | Bandwidth |
|---------|-----|-----|---------|-----------|
| **Frontend** | 512MB | Shared | Ephemeral | 100GB/month |
| **Backend** | 512MB | Shared | Ephemeral | 100GB/month |
| **ML Service** | 512MB | Shared | Ephemeral | 100GB/month |
| **Database** | Shared | Shared | 1GB | Included |

**Note:** "Ephemeral" means files are deleted when service restarts. Use database for persistent data!

---

## ⚡ Performance Characteristics

### **Cold Start Times (After 15 min inactivity)**
- Frontend: ~10-20 seconds
- Backend: ~30-60 seconds (Java startup)
- ML Service: ~20-30 seconds (model loading)
- Database: Always on (no cold start)

### **Warm Response Times**
- Frontend: <100ms
- Backend API: 100-300ms
- ML Predictions: 200-500ms
- Database queries: 10-50ms

### **Concurrent Users**
- Free tier: ~10-20 concurrent users
- Paid tier: 100+ concurrent users

---

## 🔄 Deployment Process

### **Automatic Deployment (CI/CD)**
```
Developer pushes to GitHub
    ↓
GitHub webhook notifies Render
    ↓
Render pulls latest code
    ↓
Render runs build command
    ↓
Render runs tests (if configured)
    ↓
Render deploys new version
    ↓
Zero-downtime deployment
    ↓
New version live
```

### **Build Times**
- Frontend: ~3-5 minutes
- Backend: ~10-15 minutes (Maven downloads)
- ML Service: ~3-5 minutes
- Total: ~15-20 minutes for first deployment

### **Subsequent Deployments**
- Faster due to caching
- Frontend: ~2-3 minutes
- Backend: ~5-8 minutes
- ML Service: ~2-3 minutes

---

## 💾 Data Persistence

### **What Persists:**
- ✅ PostgreSQL database data
- ✅ Environment variables
- ✅ Service configurations

### **What Doesn't Persist:**
- ❌ Files uploaded to services (use cloud storage like S3)
- ❌ Logs older than 7 days (free tier)
- ❌ In-memory data (cleared on restart)

### **Solution for File Uploads:**
Use cloud storage:
- AWS S3
- Cloudinary
- Vercel Blob Storage
- Render Disk (paid feature)

---

## 📈 Scaling Options

### **Vertical Scaling (More Resources)**
Upgrade individual services:
- Starter: $7/month (1GB RAM)
- Standard: $25/month (2GB RAM)
- Pro: $85/month (4GB RAM)

### **Horizontal Scaling (More Instances)**
- Available on paid plans
- Load balancing included
- Auto-scaling available

### **Database Scaling**
- Starter: $7/month (1GB)
- Standard: $20/month (10GB)
- Pro: $90/month (100GB)

---

## 🔍 Monitoring

### **Built-in Monitoring:**
- ✅ Real-time logs
- ✅ CPU/Memory metrics
- ✅ Request counts
- ✅ Response times
- ✅ Error rates

### **Alerts:**
- ✅ Email notifications
- ✅ Slack integration
- ✅ Webhook notifications
- ✅ Custom alerts (paid plans)

### **External Monitoring:**
Recommended tools:
- UptimeRobot (keep services awake)
- Sentry (error tracking)
- LogRocket (session replay)
- Google Analytics (user analytics)

---

## 🎯 Best Practices

### **1. Environment Variables**
- ✅ Never commit secrets to Git
- ✅ Use different values for dev/prod
- ✅ Document all required variables

### **2. Database**
- ✅ Regular backups (export data)
- ✅ Use migrations for schema changes
- ✅ Monitor database size

### **3. Logging**
- ✅ Log important events
- ✅ Don't log sensitive data
- ✅ Use structured logging

### **4. Error Handling**
- ✅ Graceful error messages
- ✅ Retry logic for external services
- ✅ Circuit breakers for ML service

### **5. Performance**
- ✅ Cache frequently accessed data
- ✅ Optimize database queries
- ✅ Compress responses
- ✅ Use CDN for static assets

---

## 🚨 Limitations to Know

### **Free Tier Constraints:**
1. **Services sleep after 15 minutes** - First request is slow
2. **Database expires after 90 days** - Need to migrate
3. **750 hours/month per service** - Can't run all 24/7
4. **No custom domains on free tier** - Use .onrender.com subdomain
5. **Limited bandwidth** - 100GB/month per service
6. **No SLA** - No uptime guarantee

### **Technical Constraints:**
1. **No persistent file storage** - Use cloud storage
2. **No root access** - Can't install system packages
3. **Limited build time** - 15 minutes max
4. **Limited memory** - 512MB on free tier
5. **Shared CPU** - Performance varies

---

## 💡 Tips for Success

1. **Start with ML Service** - It's fastest to deploy
2. **Then Backend** - Takes longest, start early
3. **Finally Frontend** - Needs backend URL
4. **Test each service** - Use /health endpoints
5. **Monitor logs** - Watch for errors
6. **Be patient** - First deployment is slow
7. **Use UptimeRobot** - Keep services awake
8. **Backup database** - Before 90-day expiry
9. **Document URLs** - Save all service URLs
10. **Plan for upgrade** - When ready for production

---

**This architecture gives you a fully functional, cloud-hosted disaster management system for FREE!** 🎉
