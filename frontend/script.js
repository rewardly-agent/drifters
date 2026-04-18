const API_BASE_URL = 'http://localhost:8080/api/rewards';
const AUTH_API_URL = 'http://localhost:8080/api/auth';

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

    fetch(`${AUTH_API_URL}/validate`, {
        headers: { 'Authorization': `Bearer ${token}` }
    }).then(response => {
        if (!response.ok) {
            localStorage.removeItem('jwt_token');
            localStorage.removeItem('username');
            window.location.href = 'login.html';
        } else {
            const username = localStorage.getItem('username');
            if (username) updateUserInfo(username);
        }
    }).catch(() => {
        window.location.href = 'login.html';
    });
}

function updateUserInfo(username) {
    const userInfo = document.getElementById('userInfo');
    if (userInfo) userInfo.textContent = `Welcome, ${username}`;
}

function logout() {
    localStorage.removeItem('jwt_token');
    localStorage.removeItem('username');
    window.location.href = 'login.html';
}

function checkBackendHealth() {
    fetch(`${API_BASE_URL}/health`, { headers: getAuthHeaders() })
        .then(response => response.json())
        .then(() => {
            document.getElementById('statusIndicator').classList.add('online');
            document.getElementById('statusText').textContent = 'Connected to backend';
        })
        .catch(() => {
            document.getElementById('statusIndicator').classList.add('offline');
            document.getElementById('statusText').textContent = 'Backend offline';
        });
}

function showTab(tabName, event) {
    document.querySelectorAll('.tab-content').forEach(tab => tab.classList.remove('active'));
    document.querySelectorAll('.tab-btn').forEach(btn => btn.classList.remove('active'));
    document.getElementById(tabName).classList.add('active');
    if (event && event.target) event.target.classList.add('active');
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
        const response = await fetch(`${API_BASE_URL}/vouchers/catalog`, { headers: getAuthHeaders() });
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
        const response = await fetch(`${API_BASE_URL}/users/${encodeURIComponent(userId)}/balance`, { headers: getAuthHeaders() });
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
            { method: 'POST', headers: getAuthHeaders() }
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
        points: parseInt(document.getElementById('deductPointsInput').value),
        voucherCode: document.getElementById('voucherCode').value
    };
    const email = document.getElementById('deductEmail').value;
    if (email) requestBody.email = email;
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
        const response = await fetch(`${API_BASE_URL}/users/${userId}/transactions`, { headers: getAuthHeaders() });
        const data = await response.json();
        displayResult('transactionResult', data, !response.ok);
    } catch (error) {
        displayResult('transactionResult', { error: error.message }, true);
    }
}
