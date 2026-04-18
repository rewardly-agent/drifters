# Quick Recreation Checklist - Rewardly Platform

Use this as a step-by-step checklist when recreating the project from scratch.

## Prerequisites Checklist

- [ ] Java 17 or higher installed (`java -version`)
- [ ] Maven 3.6+ installed (`mvn -version`)
- [ ] Python 3 installed (for frontend server)
- [ ] Text editor or IDE (VS Code, IntelliJ, etc.)
- [ ] Xoxoday API credentials (client ID, secret, access token)

---

## Step-by-Step Recreation

### Phase 1: Project Setup (5 minutes)

- [ ] Create root directory: `mkdir reward-platform && cd reward-platform`
- [ ] Create backend directory: `mkdir -p backend/src/main/{java,resources}`
- [ ] Create frontend directory: `mkdir frontend`
- [ ] Create package structure: `mkdir -p backend/src/main/java/com/reward/platform/{config,security,auth,controller,service,model}`

### Phase 2: Backend Configuration (10 minutes)

- [ ] Create `backend/pom.xml` with all dependencies
- [ ] Create `backend/src/main/resources/application.properties`
- [ ] Update Xoxoday API credentials in properties file
- [ ] Create `.gitignore` in root directory

### Phase 3: Backend Core Classes (30 minutes)

**Main Application:**
- [ ] `RewardPlatformApplication.java` - Main entry point

**Configuration:**
- [ ] `XoxodayConfig.java` - Xoxoday API config
- [ ] `WebConfig.java` - CORS configuration

**Security:**
- [ ] `JwtUtil.java` - JWT token utilities
- [ ] `JwtAuthenticationFilter.java` - JWT filter
- [ ] `SecurityConfig.java` - Spring Security config

**Authentication:**
- [ ] `LoginRequest.java` - Login DTO
- [ ] `LoginResponse.java` - Login response DTO
- [ ] `AuthController.java` - Auth endpoints

**Models:**
- [ ] `ApiResponse.java` - Standard API response wrapper
- [ ] `VoucherRequest.java` - Voucher redemption request
- [ ] `RedeemPointsRequest.java` - Points deduction request
- [ ] `UserBalance.java` - User balance model
- [ ] `VoucherInfo.java` - Voucher info model

**Service:**
- [ ] `XoxodayService.java` - Xoxoday API integration (largest file)

**Controller:**
- [ ] `RewardController.java` - REST endpoints

### Phase 4: Frontend Files (20 minutes)

- [ ] Create `frontend/login.html` - Login page
- [ ] Create `frontend/index.html` - Main dashboard
- [ ] Create `frontend/styles.css` - All styles
- [ ] Create `frontend/script.js` - All JavaScript

### Phase 5: Utility Scripts (5 minutes)

- [ ] Create `start-backend.sh` and make executable
- [ ] Create `start-frontend.sh` and make executable
- [ ] Create `README.md` (optional)

### Phase 6: Build and Test (10 minutes)

- [ ] Build backend: `cd backend && mvn clean install`
- [ ] Start backend: `mvn spring-boot:run`
- [ ] Verify backend is running on http://localhost:8080
- [ ] Start frontend: `cd frontend && python3 -m http.server 3000`
- [ ] Open http://localhost:3000/login.html
- [ ] Login with admin/admin
- [ ] Test all features in dashboard

---

## File Checklist

### Backend Files (15 Java files + 2 config files)

```
backend/
├── pom.xml ✓
├── src/main/
│   ├── java/com/reward/platform/
│   │   ├── RewardPlatformApplication.java ✓
│   │   ├── config/
│   │   │   ├── XoxodayConfig.java ✓
│   │   │   └── WebConfig.java ✓
│   │   ├── security/
│   │   │   ├── JwtUtil.java ✓
│   │   │   ├── JwtAuthenticationFilter.java ✓
│   │   │   └── SecurityConfig.java ✓
│   │   ├── auth/
│   │   │   ├── LoginRequest.java ✓
│   │   │   ├── LoginResponse.java ✓
│   │   │   └── AuthController.java ✓
│   │   ├── model/
│   │   │   ├── ApiResponse.java ✓
│   │   │   ├── VoucherRequest.java ✓
│   │   │   ├── RedeemPointsRequest.java ✓
│   │   │   ├── UserBalance.java ✓
│   │   │   └── VoucherInfo.java ✓
│   │   ├── service/
│   │   │   └── XoxodayService.java ✓
│   │   └── controller/
│   │       └── RewardController.java ✓
│   └── resources/
│       └── application.properties ✓
```

### Frontend Files (4 files)

```
frontend/
├── login.html ✓
├── index.html ✓
├── styles.css ✓
└── script.js ✓
```

### Root Files (3 files)

```
reward-platform/
├── .gitignore ✓
├── start-backend.sh ✓
└── start-frontend.sh ✓
```

---

## Configuration Checklist

### Must Update These Values:

**In `backend/src/main/resources/application.properties`:**

```properties
# Replace these with your actual Xoxoday credentials
xoxoday.api.client-id=YOUR_CLIENT_ID_HERE
xoxoday.api.secret=YOUR_SECRET_HERE
xoxoday.api.access-token=YOUR_ACCESS_TOKEN_HERE

# Optional: Change admin credentials
admin.username=admin
admin.password=admin

# Optional: Change JWT secret (should be 256+ bits)
jwt.secret=your-custom-secret-key-here
```

---

## Testing Checklist

### Backend Tests:

- [ ] Health check: `curl http://localhost:8080/api/rewards/health` (should fail with 401)
- [ ] Login: `curl -X POST http://localhost:8080/api/auth/login -H "Content-Type: application/json" -d '{"username":"admin","password":"admin"}'`
- [ ] Get JWT token from response
- [ ] Health check with token: Works
- [ ] Get catalog with token: Returns vouchers
- [ ] Check user balance: Returns balance data

### Frontend Tests:

- [ ] Login page loads at http://localhost:3000/login.html
- [ ] Can login with admin/admin
- [ ] Redirects to dashboard after login
- [ ] Status indicator shows "Connected to backend" (green)
- [ ] Username displayed in header
- [ ] All 5 tabs are clickable
- [ ] Can load voucher catalog
- [ ] Can check user balance
- [ ] Can issue points
- [ ] Can deduct points
- [ ] Can view transactions
- [ ] Logout works and redirects to login

---

## Common Issues and Solutions

### Issue: Maven build fails
**Solution**: 
```bash
mvn clean
mvn install -U  # Force update dependencies
```

### Issue: Port 8080 already in use
**Solution**:
```bash
lsof -i :8080
kill -9 <PID>
```

### Issue: CORS error in browser
**Solution**: 
- Check `cors.allowed-origins` in application.properties
- Restart backend server

### Issue: 401 Unauthorized on all requests
**Solution**:
- Token expired (24 hour limit)
- Logout and login again
- Check token is being sent in Authorization header

### Issue: Xoxoday API returns 401
**Solution**:
- Verify API credentials in application.properties
- Check if access token is expired
- Try regenerating access token from Xoxoday

---

## Quick Command Reference

### Build Commands:
```bash
cd backend
mvn clean install              # Build project
mvn spring-boot:run            # Run backend
mvn test                       # Run tests
```

### Frontend Commands:
```bash
cd frontend
python3 -m http.server 3000    # Start frontend server
open login.html                # Open in browser (macOS)
```

### Make Scripts Executable:
```bash
chmod +x start-backend.sh
chmod +x start-frontend.sh
```

### Run Scripts:
```bash
./start-backend.sh             # Start backend
./start-frontend.sh            # Start frontend
```

---

## Time Estimate

| Phase | Time | Task |
|-------|------|------|
| Phase 1 | 5 min | Project setup and directory structure |
| Phase 2 | 10 min | Backend configuration files |
| Phase 3 | 30 min | All Java classes (15 files) |
| Phase 4 | 20 min | All frontend files (4 files) |
| Phase 5 | 5 min | Utility scripts |
| Phase 6 | 10 min | Build, run, and test |
| **Total** | **~80 min** | **Complete project recreation** |

---

## Verification Checklist

### Final Verification:

- [ ] Backend compiles without errors
- [ ] Backend starts on port 8080
- [ ] Can login and receive JWT token
- [ ] JWT token validates correctly
- [ ] All API endpoints respond (with token)
- [ ] Frontend loads without console errors
- [ ] Can navigate all tabs
- [ ] Status indicator shows connection
- [ ] Xoxoday API calls work (if credentials provided)
- [ ] Logout redirects to login page

---

## Success Criteria

✅ **Project is successfully recreated when:**

1. Backend builds and runs on port 8080
2. Frontend serves on port 3000
3. Can login with admin/admin
4. JWT token authentication works
5. All 8 API endpoints respond correctly
6. Frontend UI displays without errors
7. Can test all features in dashboard
8. Xoxoday integration works (with valid credentials)

---

## Next Steps After Recreation

1. **Get Xoxoday Credentials**: Contact Xoxoday for API access
2. **Update Configuration**: Add real API credentials
3. **Test with Real Data**: Test voucher redemption and points
4. **Security Hardening**: Change default passwords, use BCrypt
5. **Production Deployment**: Add HTTPS, environment variables
6. **Add Features**: Implement additional requirements
7. **Documentation**: Create API documentation

---

## Quick Reference URLs

- **Backend**: http://localhost:8080
- **Frontend**: http://localhost:3000
- **Login Page**: http://localhost:3000/login.html
- **Dashboard**: http://localhost:3000/index.html
- **Health Check**: http://localhost:8080/api/rewards/health
- **Login API**: http://localhost:8080/api/auth/login

---

## Default Credentials

- **Username**: `admin`
- **Password**: `admin`
- **JWT Expiry**: 24 hours

**⚠️ IMPORTANT**: Change these in production!

---

## Key Technologies

- **Backend**: Java 17, Spring Boot 3.2.0, Spring Security, JWT 0.12.3
- **Frontend**: HTML5, CSS3, Vanilla JavaScript
- **Build Tool**: Maven 3.9+
- **Authentication**: JWT with HMAC-SHA384
- **External API**: Xoxoday GraphQL-style API

---

## File Size Reference

| File | Lines | Complexity |
|------|-------|------------|
| XoxodayService.java | ~290 | High |
| RewardController.java | ~100 | Medium |
| SecurityConfig.java | ~40 | Medium |
| JwtUtil.java | ~80 | Medium |
| login.html | ~260 | Low |
| index.html | ~180 | Low |
| styles.css | ~350 | Low |
| script.js | ~240 | Medium |

---

**Total Project**: ~2000 lines of code across 22 files

Good luck with your recreation! 🚀
