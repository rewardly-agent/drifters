# Complete Project Recreation Guide Part 2: Frontend & Deployment

## Part 3 (Continued): Frontend Implementation

### Step 12: Main Dashboard UI (index.html)

**Location**: `frontend/index.html`

```html
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Rewardly - Reward Platform</title>
    <link rel="stylesheet" href="styles.css">
</head>
<body>
<div class="container">
    <header>
        <h1>🎁 Rewardly</h1>
        <div class="header-right">
            <span id="userInfo" class="user-info"></span>
            <button onclick="logout()" class="btn btn-secondary">Logout</button>
        </div>
    </header>

    <div class="status-bar">
        <div class="status">
            <span class="status-indicator" id="statusIndicator"></span>
            <span id="statusText">Checking connection...</span>
        </div>
    </div>

    <nav class="tabs">
        <button class="tab-btn active" onclick="showTab('catalog')">Voucher Catalog</button>
        <button class="tab-btn" onclick="showTab('balance')">Check Balance</button>
        <button class="tab-btn" onclick="showTab('redeem')">Redeem Voucher</button>
        <button class="tab-btn" onclick="showTab('points')">Manage Points</button>
        <button class="tab-btn" onclick="showTab('transactions')">Transactions</button>
    </nav>

    <main>
        <!-- Voucher Catalog Tab -->
        <div id="catalog" class="tab-content active">
            <h2>Voucher Catalog</h2>
            <button onclick="fetchVoucherCatalog()" class="btn btn-primary">Load Catalog</button>
            <div id="catalogResult" class="result-box"></div>
        </div>

        <!-- Check Balance Tab -->
        <div id="balance" class="tab-content">
            <h2>Check User Balance</h2>
            <form onsubmit="fetchUserBalance(event)">
                <div class="form-group">
                    <label>User ID:</label>
                    <input type="text" id="balanceUserId" placeholder="Enter user ID" required>
                </div>
                <button type="submit" class="btn btn-primary">Check Balance</button>
            </form>
            <div id="balanceResult" class="result-box"></div>
        </div>

        <!-- Redeem Voucher Tab -->
        <div id="redeem" class="tab-content">
            <h2>Redeem Voucher</h2>
            <form onsubmit="redeemVoucher(event)">
                <div class="form-group">
                    <label>Product ID:</label>
                    <input type="text" id="productId" placeholder="e.g., 55395" required>
                </div>
                <div class="form-group">
                    <label>Value:</label>
                    <input type="number" id="voucherValue" placeholder="e.g., 100" required>
                </div>
                <div class="form-group">
                    <label>Currency:</label>
                    <input type="text" id="currency" placeholder="e.g., USD" value="USD" required>
                </div>
                <div class="form-group">
                    <label>User Email:</label>
                    <input type="email" id="userEmail" placeholder="user@example.com" required>
                </div>
                <button type="submit" class="btn btn-primary">Redeem Voucher</button>
            </form>
            <div id="redeemResult" class="result-box"></div>
        </div>

        <!-- Manage Points Tab -->
        <div id="points" class="tab-content">
            <h2>Manage Points</h2>

            <h3>Issue Points</h3>
            <form onsubmit="issuePoints(event)">
                <div class="form-group">
                    <label>User ID:</label>
                    <input type="text" id="issueUserId" placeholder="Enter user ID" required>
                </div>
                <div class="form-group">
                    <label>Points:</label>
                    <input type="number" id="issuePoints" placeholder="e.g., 100" required>
                </div>
                <div class="form-group">
                    <label>Description:</label>
                    <input type="text" id="issueDescription" placeholder="e.g., Welcome bonus" required>
                </div>
                <button type="submit" class="btn btn-primary">Issue Points</button>
            </form>
            <div id="issueResult" class="result-box"></div>

            <hr style="margin: 30px 0;">

            <h3>Deduct Points</h3>
            <form onsubmit="deductPoints(event)">
                <div class="form-group">
                    <label>User ID:</label>
                    <input type="text" id="deductUserId" placeholder="Enter user ID" required>
                </div>
                <div class="form-group">
                    <label>Points:</label>
                    <input type="number" id="deductPoints" placeholder="e.g., 50" required>
                </div>
                <div class="form-group">
                    <label>Voucher Code:</label>
                    <input type="text" id="voucherCode" placeholder="Enter voucher code" required>
                </div>
                <div class="form-group">
                    <label>Email (optional):</label>
                    <input type="email" id="deductEmail" placeholder="user@example.com">
                </div>
                <button type="submit" class="btn btn-primary">Deduct Points</button>
            </form>
            <div id="deductResult" class="result-box"></div>
        </div>

        <!-- Transactions Tab -->
        <div id="transactions" class="tab-content">
            <h2>Transaction History</h2>
            <form onsubmit="fetchTransactions(event)">
                <div class="form-group">
                    <label>User ID:</label>
                    <input type="text" id="transactionUserId" placeholder="Enter user ID" required>
                </div>
                <button type="submit" class="btn btn-primary">Fetch Transactions</button>
            </form>
            <div id="transactionResult" class="result-box"></div>
        </div>
    </main>

    <footer>
        <p>&copy; 2024 Rewardly - Xoxoday Integration Platform</p>
    </footer>
</div>

<script src="script.js"></script>
</body>
</html>
```

### Step 13: Styles (styles.css)

**Location**: `frontend/styles.css`

```css
* {
    margin: 0;
    padding: 0;
    box-sizing: border-box;
}

body {
    font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, Oxygen, Ubuntu, Cantarell, sans-serif;
    background: #f5f7fa;
    color: #333;
    line-height: 1.6;
}

.container {
    max-width: 1200px;
    margin: 0 auto;
    padding: 20px;
}

header {
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    padding: 20px 30px;
    border-radius: 10px;
    margin-bottom: 20px;
    display: flex;
    justify-content: space-between;
    align-items: center;
    box-shadow: 0 5px 15px rgba(0, 0, 0, 0.1);
}

header h1 {
    color: white;
    font-size: 1.8em;
}

.header-right {
    display: flex;
    align-items: center;
    gap: 15px;
}

.user-info {
    color: white;
    font-weight: 500;
}

.status-bar {
    background: white;
    padding: 15px 20px;
    border-radius: 8px;
    margin-bottom: 20px;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.status {
    display: flex;
    align-items: center;
    gap: 10px;
}

.status-indicator {
    width: 12px;
    height: 12px;
    border-radius: 50%;
    background: #ccc;
    animation: pulse 2s infinite;
}

.status-indicator.online {
    background: #28a745;
}

.status-indicator.offline {
    background: #dc3545;
    animation: none;
}

@keyframes pulse {
    0%, 100% {
        opacity: 1;
    }
    50% {
        opacity: 0.5;
    }
}

.tabs {
    display: flex;
    gap: 10px;
    margin-bottom: 20px;
    overflow-x: auto;
}

.tab-btn {
    padding: 12px 24px;
    border: none;
    background: white;
    border-radius: 8px;
    cursor: pointer;
    font-weight: 500;
    transition: all 0.3s;
    white-space: nowrap;
}

.tab-btn:hover {
    background: #f0f0f0;
}

.tab-btn.active {
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    color: white;
}

main {
    background: white;
    padding: 30px;
    border-radius: 10px;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
    min-height: 500px;
}

.tab-content {
    display: none;
}

.tab-content.active {
    display: block;
}

h2 {
    margin-bottom: 20px;
    color: #333;
}

h3 {
    margin-bottom: 15px;
    color: #555;
}

.form-group {
    margin-bottom: 20px;
}

.form-group label {
    display: block;
    margin-bottom: 8px;
    color: #555;
    font-weight: 500;
}

.form-group input,
.form-group select {
    width: 100%;
    max-width: 500px;
    padding: 10px 15px;
    border: 2px solid #e9ecef;
    border-radius: 6px;
    font-size: 14px;
    transition: border-color 0.3s;
}

.form-group input:focus,
.form-group select:focus {
    outline: none;
    border-color: #667eea;
}

.btn {
    padding: 10px 24px;
    border: none;
    border-radius: 6px;
    font-size: 14px;
    font-weight: 600;
    cursor: pointer;
    transition: all 0.3s;
}

.btn-primary {
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    color: white;
}

.btn-primary:hover {
    transform: translateY(-2px);
    box-shadow: 0 5px 15px rgba(102, 126, 234, 0.4);
}

.btn-secondary {
    background: white;
    color: #667eea;
    border: 2px solid #667eea;
}

.btn-secondary:hover {
    background: #667eea;
    color: white;
}

.result-box {
    margin-top: 20px;
    padding: 20px;
    background: #f8f9fa;
    border-radius: 8px;
    border-left: 4px solid #667eea;
    max-height: 500px;
    overflow-y: auto;
}

.result-box pre {
    white-space: pre-wrap;
    word-wrap: break-word;
    font-family: 'Monaco', 'Courier New', monospace;
    font-size: 13px;
    line-height: 1.5;
}

.result-box.result-error {
    border-left-color: #dc3545;
    background: #f8d7da;
}

.result-box.result-success {
    border-left-color: #28a745;
    background: #d4edda;
}

.loading {
    display: flex;
    align-items: center;
    justify-content: center;
    padding: 40px;
}

.loading::after {
    content: "";
    width: 40px;
    height: 40px;
    border: 4px solid #f3f3f3;
    border-top: 4px solid #667eea;
    border-radius: 50%;
    animation: spin 1s linear infinite;
}

@keyframes spin {
    0% { transform: rotate(0deg); }
    100% { transform: rotate(360deg); }
}

footer {
    text-align: center;
    padding: 20px;
    margin-top: 30px;
    color: #666;
}

@media (max-width: 768px) {
    header {
        flex-direction: column;
        gap: 15px;
    }

    .tabs {
        flex-direction: column;
    }

    .tab-btn {
        width: 100%;
    }

    main {
        padding: 20px;
    }
}
```

### Step 14: Application JavaScript (script.js)

**Location**: `frontend/script.js`

```javascript
const API_BASE_URL = 'http://localhost:8080/api/rewards';
const AUTH_API_URL = 'http://localhost:8080/api/auth';

// Check authentication and backend health on load
window.addEventListener('load', () => {
    checkAuthentication();
    checkBackendHealth();
});

function getAuthToken() {
    return localStorage.getItem('jwt_token');
}

function getAuthHeaders() {
    const token = getAuthToken();
    return {
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${token}`
    };
}

function checkAuthentication() {
    const token = getAuthToken();
    if (!token) {
        window.location.href = 'login.html';
        return;
    }

    // Validate token
    fetch(`${AUTH_API_URL}/validate`, {
        headers: {
            'Authorization': `Bearer ${token}`
        }
    }).then(response => {
        if (!response.ok) {
            localStorage.removeItem('jwt_token');
            localStorage.removeItem('username');
            window.location.href = 'login.html';
        } else {
            // Show username in UI
            const username = localStorage.getItem('username');
            if (username) {
                updateUserInfo(username);
            }
        }
    }).catch(error => {
        console.error('Authentication error:', error);
        window.location.href = 'login.html';
    });
}

function updateUserInfo(username) {
    const userInfo = document.getElementById('userInfo');
    if (userInfo) {
        userInfo.textContent = `Welcome, ${username}`;
    }
}

function logout() {
    localStorage.removeItem('jwt_token');
    localStorage.removeItem('username');
    window.location.href = 'login.html';
}

function checkBackendHealth() {
    fetch(`${API_BASE_URL}/health`, {
        headers: getAuthHeaders()
    })
        .then(response => response.json())
        .then(data => {
            const indicator = document.getElementById('statusIndicator');
            const statusText = document.getElementById('statusText');
            indicator.classList.remove('offline');
            indicator.classList.add('online');
            statusText.textContent = 'Connected to backend';
        })
        .catch(error => {
            const indicator = document.getElementById('statusIndicator');
            const statusText = document.getElementById('statusText');
            indicator.classList.remove('online');
            indicator.classList.add('offline');
            statusText.textContent = 'Backend offline';
        });
}

function showTab(tabName) {
    const tabs = document.querySelectorAll('.tab-content');
    const buttons = document.querySelectorAll('.tab-btn');

    tabs.forEach(tab => tab.classList.remove('active'));
    buttons.forEach(btn => btn.classList.remove('active'));

    document.getElementById(tabName).classList.add('active');
    event.target.classList.add('active');
}

function displayResult(elementId, data, isError = false) {
    const resultBox = document.getElementById(elementId);
    resultBox.textContent = '';

    const pre = document.createElement('pre');
    pre.textContent = JSON.stringify(data, null, 2);
    resultBox.appendChild(pre);

    resultBox.className = isError ? 'result-box result-error' : 'result-box result-success';
}

function showLoading(elementId) {
    const resultBox = document.getElementById(elementId);
    resultBox.textContent = '';

    const loadingDiv = document.createElement('div');
    loadingDiv.className = 'loading';
    resultBox.appendChild(loadingDiv);

    resultBox.className = 'result-box';
}

async function fetchVoucherCatalog() {
    showLoading('catalogResult');
    try {
        const response = await fetch(`${API_BASE_URL}/vouchers/catalog`, {
            headers: getAuthHeaders()
        });
        const data = await response.json();
        displayResult('catalogResult', data, !response.ok);
    } catch (error) {
        displayResult('catalogResult', { error: error.message }, true);
    }
}

async function fetchUserBalance(event) {
    event.preventDefault();
    const userId = document.getElementById('balanceUserId').value;
    showLoading('balanceResult');

    try {
        const response = await fetch(`${API_BASE_URL}/users/${encodeURIComponent(userId)}/balance`, {
            headers: getAuthHeaders()
        });
        const data = await response.json();
        displayResult('balanceResult', data, !response.ok);
    } catch (error) {
        displayResult('balanceResult', { error: error.message }, true);
    }
}

async function redeemVoucher(event) {
    event.preventDefault();
    showLoading('redeemResult');

    const requestBody = {
        productId: document.getElementById('productId').value,
        value: parseInt(document.getElementById('voucherValue').value),
        currency: document.getElementById('currency').value,
        userEmail: document.getElementById('userEmail').value
    };

    try {
        const response = await fetch(`${API_BASE_URL}/vouchers/redeem`, {
            method: 'POST',
            headers: getAuthHeaders(),
            body: JSON.stringify(requestBody)
        });
        const data = await response.json();
        displayResult('redeemResult', data, !response.ok);
    } catch (error) {
        displayResult('redeemResult', { error: error.message }, true);
    }
}

async function issuePoints(event) {
    event.preventDefault();
    showLoading('issueResult');

    const userId = encodeURIComponent(document.getElementById('issueUserId').value);
    const points = encodeURIComponent(document.getElementById('issuePoints').value);
    const description = encodeURIComponent(document.getElementById('issueDescription').value);

    try {
        const response = await fetch(
            `${API_BASE_URL}/points/issue?userId=${userId}&points=${points}&description=${description}`,
            {
                method: 'POST',
                headers: getAuthHeaders()
            }
        );
        const data = await response.json();
        displayResult('issueResult', data, !response.ok);
    } catch (error) {
        displayResult('issueResult', { error: error.message }, true);
    }
}

async function deductPoints(event) {
    event.preventDefault();
    showLoading('deductResult');

    const requestBody = {
        userId: document.getElementById('deductUserId').value,
        points: parseInt(document.getElementById('deductPoints').value),
        voucherCode: document.getElementById('voucherCode').value
    };

    const email = document.getElementById('deductEmail').value;
    if (email) {
        requestBody.email = email;
    }

    try {
        const response = await fetch(`${API_BASE_URL}/points/deduct`, {
            method: 'POST',
            headers: getAuthHeaders(),
            body: JSON.stringify(requestBody)
        });
        const data = await response.json();
        displayResult('deductResult', data, !response.ok);
    } catch (error) {
        displayResult('deductResult', { error: error.message }, true);
    }
}

async function fetchTransactions(event) {
    event.preventDefault();
    const userId = encodeURIComponent(document.getElementById('transactionUserId').value);
    showLoading('transactionResult');

    try {
        const response = await fetch(`${API_BASE_URL}/users/${userId}/transactions`, {
            headers: getAuthHeaders()
        });
        const data = await response.json();
        displayResult('transactionResult', data, !response.ok);
    } catch (error) {
        displayResult('transactionResult', { error: error.message }, true);
    }
}
```

---

## Part 4: Utility Scripts & Configuration

### Step 15: Start Scripts

#### start-backend.sh
**Location**: `start-backend.sh`

```bash
#!/bin/bash

echo "Starting Reward Platform Backend..."
cd backend

# Check if Maven is installed
if ! command -v mvn &> /dev/null; then
    echo "Maven is not installed. Please install Maven first."
    exit 1
fi

# Clean and build
echo "Building the application..."
mvn clean install

# Start Spring Boot application
echo "Starting Spring Boot application on port 8080..."
mvn spring-boot:run
```

Make it executable:
```bash
chmod +x start-backend.sh
```

#### start-frontend.sh
**Location**: `start-frontend.sh`

```bash
#!/bin/bash

echo "Starting Reward Platform Frontend..."
cd frontend

# Check if Python 3 is available
if command -v python3 &> /dev/null; then
    echo "Starting Python HTTP server on port 3000..."
    python3 -m http.server 3000
elif command -v python &> /dev/null; then
    echo "Starting Python HTTP server on port 3000..."
    python -m http.server 3000
else
    echo "Python is not installed. Please install Python or open frontend/login.html manually."
    exit 1
fi
```

Make it executable:
```bash
chmod +x start-frontend.sh
```

### Step 16: .gitignore

**Location**: `.gitignore`

```
# Maven
target/
pom.xml.tag
pom.xml.releaseBackup
pom.xml.versionsBackup
pom.xml.next
release.properties
dependency-reduced-pom.xml
buildNumber.properties
.mvn/timing.properties
.mvn/wrapper/maven-wrapper.jar

# Java
*.class
*.log
*.jar
*.war
*.ear
hs_err_pid*

# IDE
.idea/
*.iml
.vscode/
*.swp
*.swo
*~

# OS
.DS_Store
Thumbs.db

# Application properties with secrets
application-local.properties
```

---

## Part 5: Building and Running

### Step 17: Build the Backend

```bash
cd backend
mvn clean install
```

Expected output:
```
[INFO] BUILD SUCCESS
[INFO] Total time: XX.XXX s
```

### Step 18: Run the Backend

```bash
mvn spring-boot:run
```

Or use the script:
```bash
./start-backend.sh
```

Backend will start on: **http://localhost:8080**

### Step 19: Run the Frontend

**Option A - Using Script:**
```bash
./start-frontend.sh
```

**Option B - Using Python directly:**
```bash
cd frontend
python3 -m http.server 3000
```

**Option C - Open directly:**
```bash
open frontend/login.html  # macOS
xdg-open frontend/login.html  # Linux
```

Frontend will be available on: **http://localhost:3000**

---

## Part 6: Testing the Application

### Step 20: Login

1. Open **http://localhost:3000/login.html**
2. Enter credentials:
   - **Username**: `admin`
   - **Password**: `admin`
3. Click "Sign In"
4. You'll be redirected to the dashboard

### Step 21: Test Features

#### 1. Check Backend Connection
- The status indicator should show "Connected to backend" in green

#### 2. Load Voucher Catalog
- Go to "Voucher Catalog" tab
- Click "Load Catalog"
- You should see Xoxoday's available vouchers

#### 3. Check User Balance
- Go to "Check Balance" tab
- Enter a User ID (e.g., "USER123")
- Click "Check Balance"

#### 4. Issue Points
- Go to "Manage Points" tab
- Fill in Issue Points form
- Click "Issue Points"

#### 5. Deduct Points
- Scroll to "Deduct Points" section
- Fill in the form
- Click "Deduct Points"

#### 6. Redeem Voucher
- Go to "Redeem Voucher" tab
- Enter product ID (get from catalog)
- Enter value, currency, and email
- Click "Redeem Voucher"

#### 7. View Transactions
- Go to "Transactions" tab
- Enter User ID
- Click "Fetch Transactions"

---

## Part 7: Testing with cURL/Postman

### Login and Get JWT Token

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin"}'
```

Response:
```json
{
  "success": true,
  "message": "Login successful",
  "data": {
    "token": "eyJhbGci...",
    "username": "admin",
    "expiresIn": 86400000
  }
}
```

### Use Token for API Calls

```bash
# Save token
TOKEN="your-jwt-token-here"

# Health check
curl http://localhost:8080/api/rewards/health \
  -H "Authorization: Bearer $TOKEN"

# Get voucher catalog
curl http://localhost:8080/api/rewards/vouchers/catalog \
  -H "Authorization: Bearer $TOKEN"

# Check user balance
curl http://localhost:8080/api/rewards/users/USER123/balance \
  -H "Authorization: Bearer $TOKEN"

# Issue points
curl -X POST "http://localhost:8080/api/rewards/points/issue?userId=USER123&points=100&description=Welcome%20bonus" \
  -H "Authorization: Bearer $TOKEN"
```

---

## Part 8: Key Features Summary

### What This Project Does

1. **Authentication System**
   - JWT-based authentication with 24-hour token expiry
   - Secure login/logout flow
   - Token validation on every request

2. **Xoxoday API Integration**
   - OAuth token management with caching
   - GraphQL-style API requests
   - Automatic token refresh

3. **Voucher Management**
   - Browse voucher catalog
   - Redeem vouchers for gift cards
   - Get voucher details

4. **Points Management**
   - Issue points to users
   - Deduct points from users
   - Check user balance

5. **Transaction History**
   - View user transaction history
   - Track all redemptions and operations

6. **Frontend Dashboard**
   - Beautiful gradient UI design
   - Tab-based navigation
   - Real-time backend status indicator
   - Responsive design

---

## Part 9: Important Configuration

### Xoxoday API Credentials

You need to obtain the following from Xoxoday:

1. **Client ID**: Your Xoxoday API client ID
2. **Secret**: Your Xoxoday API secret
3. **Access Token**: (Optional) Pre-configured access token

Update in `backend/src/main/resources/application.properties`:

```properties
xoxoday.api.client-id=YOUR_CLIENT_ID
xoxoday.api.secret=YOUR_SECRET
xoxoday.api.access-token=YOUR_ACCESS_TOKEN
```

### Security Considerations

**For Production Deployment:**

1. Change default admin credentials
2. Use BCrypt for password hashing
3. Move secrets to environment variables
4. Enable HTTPS only
5. Set secure CORS origins
6. Implement rate limiting
7. Add request logging
8. Implement token refresh mechanism

---

## Part 10: Architecture Overview

### Backend Architecture

```
┌─────────────────┐
│  REST Controller │  (RewardController, AuthController)
└────────┬────────┘
         │
┌────────▼────────┐
│     Service     │  (XoxodayService)
└────────┬────────┘
         │
┌────────▼────────┐
│  External API   │  (Xoxoday GraphQL API)
└─────────────────┘
```

### Security Flow

```
1. User Login → AuthController
2. Generate JWT → JwtUtil
3. Return Token → Client
4. Client stores token in localStorage
5. API Request with token → JwtAuthenticationFilter
6. Validate token → JwtUtil
7. Set Security Context → Spring Security
8. Process Request → Controller → Service
```

### Xoxoday API Request Pattern

```
POST /oauth/api
{
  "query": "plumProAPI.mutation.placeOrder",
  "tag": "plumProAPI",
  "variables": {
    "data": { ... }
  }
}
```

---

## Part 11: Troubleshooting

### Backend Won't Start

**Issue**: Port 8080 already in use
```bash
lsof -i :8080
kill -9 <PID>
```

**Issue**: Java version mismatch
```bash
export JAVA_HOME=/path/to/java17
java -version
```

### Frontend Can't Connect

**Issue**: CORS error
- Check `cors.allowed-origins` in application.properties
- Restart backend after changes

**Issue**: 401 Unauthorized
- Token expired (24-hour limit)
- Log in again to get new token

### Xoxoday API Issues

**Issue**: 401 from Xoxoday
- Check API credentials
- Verify access token is valid
- Token may have expired

**Issue**: Connection timeout
- Check Xoxoday service status
- Verify network connectivity

---

## Part 12: API Endpoints Reference

### Authentication Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/auth/login` | Login and get JWT token |
| GET | `/api/auth/validate` | Validate existing JWT token |

### Reward Endpoints (All require JWT)

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/rewards/health` | Health check |
| GET | `/api/rewards/vouchers/catalog` | Get voucher catalog |
| POST | `/api/rewards/vouchers/redeem` | Redeem voucher |
| GET | `/api/rewards/vouchers/{code}` | Get voucher details |
| GET | `/api/rewards/users/{userId}/balance` | Get user balance |
| POST | `/api/rewards/points/issue` | Issue points |
| POST | `/api/rewards/points/deduct` | Deduct points |
| GET | `/api/rewards/users/{userId}/transactions` | Get transactions |

---

## Summary

This complete guide recreates the **Rewardly** reward platform with:

✅ Java Spring Boot 3.2.0 backend with JWT authentication  
✅ Xoxoday API integration for gift cards and points  
✅ Responsive HTML/CSS/JavaScript frontend  
✅ Complete security implementation  
✅ OAuth token management  
✅ Production-ready structure  

**Default Credentials**: 
- Username: `admin`
- Password: `admin`

**Ports**:
- Backend: http://localhost:8080
- Frontend: http://localhost:3000

**Next Steps**:
1. Get Xoxoday API credentials
2. Update application.properties
3. Build and run the application
4. Test all features
5. Deploy to production (with security enhancements)
