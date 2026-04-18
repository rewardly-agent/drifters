const API_BASE   = 'http://localhost:8080/api/rewards';
const ADMIN_API  = 'http://localhost:8080/api/admin';
const AUTH_API   = 'http://localhost:8080/api/auth';

// ── Auth ─────────────────────────────────────────────────────────────────────
function getAuthToken() { return localStorage.getItem('jwt_token'); }
function getAuthHeaders() {
    return { 'Content-Type': 'application/json', 'Authorization': `Bearer ${getAuthToken()}` };
}

function checkAuthentication() {
    const token = getAuthToken();
    if (!token) { window.location.href = 'login.html'; return; }
    fetch(`${AUTH_API}/validate`, { headers: { 'Authorization': `Bearer ${token}` } })
        .then(r => {
            if (!r.ok) { localStorage.clear(); window.location.href = 'login.html'; }
            else {
                const u = localStorage.getItem('username');
                if (u) document.getElementById('userInfo').textContent = `Welcome, ${u}`;
            }
        }).catch(() => window.location.href = 'login.html');
}

function logout() { localStorage.clear(); window.location.href = 'login.html'; }

// ── Health ───────────────────────────────────────────────────────────────────
function checkBackendHealth() {
    fetch(`${API_BASE}/health`, { headers: getAuthHeaders() })
        .then(r => r.json())
        .then(d => {
            document.getElementById('statusIndicator').classList.add('online');
            const mode = d.data?.mode || 'unknown';
            document.getElementById('statusText').textContent =
                `Connected — mode: ${mode.toUpperCase()}`;
        })
        .catch(() => {
            document.getElementById('statusIndicator').classList.add('offline');
            document.getElementById('statusText').textContent = 'Backend offline';
        });
}

// ── Tab switching ─────────────────────────────────────────────────────────────
function showTab(tabName, event) {
    document.querySelectorAll('.tab-content').forEach(t => t.classList.remove('active'));
    document.querySelectorAll('.tab-btn').forEach(b => b.classList.remove('active'));
    document.getElementById(tabName).classList.add('active');
    if (event?.target) event.target.classList.add('active');

    // lazy load catalog cards when tab opens
    if (tabName === 'catalog') fetchVoucherCatalog();
}

// ── Toast ─────────────────────────────────────────────────────────────────────
function toast(msg, type = 'success') {
    const el = document.getElementById('toast');
    el.textContent = msg;
    el.className = `toast ${type} show`;
    setTimeout(() => el.className = 'toast', 3000);
}

// ── Result box helper ─────────────────────────────────────────────────────────
function showResult(id, data, isError = false) {
    const box = document.getElementById(id);
    box.style.display = 'block';
    box.innerHTML = `<pre>${JSON.stringify(data, null, 2)}</pre>`;
    box.className = `result-box ${isError ? 'result-error' : 'result-success'}`;
}

// ── Load DB users into all dropdowns ─────────────────────────────────────────
async function refreshUserList() {
    try {
        const r = await fetch(`${ADMIN_API}/users`, { headers: getAuthHeaders() });
        const json = await r.json();
        const users = json.data || [];

        const selects = ['profileUserSelect', 'issueUserSelect', 'redeemUserSelect', 'txnUserSelect'];
        selects.forEach(id => {
            const sel = document.getElementById(id);
            const cur = sel.value;
            sel.innerHTML = `<option value="">— pick a user —</option>`;
            users.forEach(u => {
                const label = u.email ? `${u.externalId} (${u.availablePoints} pts)` : `${u.externalId} (${u.availablePoints} pts)`;
                sel.innerHTML += `<option value="${u.externalId}" data-email="${u.email||u.externalId}">${label}</option>`;
            });
            if (cur) sel.value = cur;
        });

        // wire redeem user → auto-fill email
        document.getElementById('redeemUserSelect').addEventListener('change', function() {
            const opt = this.options[this.selectedIndex];
            document.getElementById('userEmail').value = opt.dataset.email || this.value;
        });
        // wire issue user select → fill manual input
        document.getElementById('issueUserSelect').addEventListener('change', function() {
            document.getElementById('issueUserId').value = this.value;
        });

        return users;
    } catch(e) { console.error('Failed to load users', e); return []; }
}

// ── USER PROFILE TAB ──────────────────────────────────────────────────────────
async function loadUserProfile() {
    const userId = document.getElementById('profileUserSelect').value;
    if (!userId) {
        document.getElementById('profileContent').style.display = 'none';
        document.getElementById('profileEmpty').style.display   = 'block';
        return;
    }
    document.getElementById('profileEmpty').style.display   = 'none';
    document.getElementById('profileContent').style.display = 'block';

    // load balance + full detail in parallel
    const [balRes, detailRes] = await Promise.all([
        fetch(`${API_BASE}/users/${encodeURIComponent(userId)}/balance`, { headers: getAuthHeaders() }).then(r => r.json()),
        fetch(`${ADMIN_API}/users/${encodeURIComponent(userId)}`, { headers: getAuthHeaders() }).then(r => r.json())
    ]);

    // balance cards
    const bal = balRes.data || {};
    document.getElementById('bc-available').textContent = (bal.availablePoints ?? 0).toLocaleString();
    document.getElementById('bc-redeemed').textContent  = (bal.redeemedPoints  ?? 0).toLocaleString();
    document.getElementById('bc-total').textContent     = (bal.totalPoints     ?? 0).toLocaleString();

    const detail = detailRes.data || {};

    // gift cards
    renderGiftCards(detail.redemptions || []);

    // recent transactions
    renderMiniTxns(detail.transactions || []);
}

function renderGiftCards(redemptions) {
    const grid = document.getElementById('giftCardsGrid');
    if (!redemptions.length) {
        grid.innerHTML = '<div class="empty-state"><div class="es-icon">🎫</div>No gift cards redeemed yet.</div>';
        return;
    }
    grid.innerHTML = redemptions.slice(0, 12).map(r => `
        <div class="gift-card">
            <span class="gc-status ${r.status.toLowerCase()}">${r.status}</span>
            <div class="gc-product">${r.productName || r.productId}</div>
            <div class="gc-code">${r.voucherCode || '—'}</div>
            <div class="gc-points">🪙 ${r.pointsUsed} points used</div>
            <div class="gc-points" style="margin-top:3px;font-size:.72rem;color:#aaa">${fmtDate(r.createdAt)}</div>
        </div>`).join('');
}

function renderMiniTxns(transactions) {
    const list = document.getElementById('miniTxnList');
    if (!transactions.length) {
        list.innerHTML = '<div class="empty-state"><div class="es-icon">📋</div>No transactions yet.</div>';
        return;
    }
    list.innerHTML = transactions.slice(0, 10).map(t => {
        const isIssue  = t.type === 'ISSUE';
        const isDeduct = t.type === 'DEDUCT';
        const pts = isIssue ? `+${t.points}` : `−${t.points}`;
        const cls = isIssue ? 'pos' : (isDeduct ? 'neg' : 'neu');
        const bc  = t.type.toLowerCase();
        return `
        <div class="mini-txn">
            <span class="txn-badge ${bc}">${t.type}</span>
            <span class="txn-pts ${cls}">${pts} pts</span>
            <span class="txn-desc">${t.description || '—'}</span>
            <span class="txn-time">${fmtDate(t.createdAt)}</span>
        </div>`;
    }).join('');
}

async function doWithdraw() {
    const userId = document.getElementById('profileUserSelect').value;
    const points = parseInt(document.getElementById('withdrawPoints').value);
    const ref    = document.getElementById('withdrawRef').value.trim();
    if (!userId) { toast('Select a user first.', 'error'); return; }
    if (!points || points < 1) { toast('Enter valid points.', 'error'); return; }
    if (!ref) { toast('Enter a reference/voucher code.', 'error'); return; }
    try {
        const r = await fetch(`${API_BASE}/points/deduct`, {
            method: 'POST',
            headers: getAuthHeaders(),
            body: JSON.stringify({ userId, points, voucherCode: ref })
        });
        const d = await r.json();
        if (d.success) {
            toast(`✅ Withdrawn ${points} pts. New balance: ${d.data.newBalance}`, 'success');
            document.getElementById('withdrawPoints').value = '';
            document.getElementById('withdrawRef').value = '';
            loadUserProfile();  // refresh cards
        } else {
            toast(`❌ ${d.message}`, 'error');
        }
    } catch(e) { toast(`Error: ${e.message}`, 'error'); }
}

// ── CATALOG TAB ───────────────────────────────────────────────────────────────
async function fetchVoucherCatalog() {
    const cardsEl = document.getElementById('catalogCards');
    cardsEl.innerHTML = '<p style="color:#9ca3af;padding:20px">Loading catalog…</p>';
    try {
        const r = await fetch(`${API_BASE}/vouchers/catalog`, { headers: getAuthHeaders() });
        const d = await r.json();
        const products = d.data?.products || [];

        const categoryColors = {
            'Shopping': '#3b82f6', 'Food & Dining': '#f59e0b', 'Entertainment': '#8b5cf6',
            'Travel': '#10b981', 'Healthcare': '#ef4444', 'Fashion': '#ec4899'
        };

        cardsEl.innerHTML = `
            <div style="margin-bottom:12px;color:#6b7280;font-size:.9rem">${products.length} vouchers available</div>
            <div style="display:grid;grid-template-columns:repeat(auto-fill,minmax(200px,1fr));gap:14px">
            ${products.map(p => {
                const color = categoryColors[p.category] || '#667eea';
                return `
                <div style="border:1px solid #e8e8e8;border-radius:12px;padding:18px;
                            border-top:4px solid ${color};background:#fff">
                    <div style="font-weight:700;margin-bottom:6px">${p.productName}</div>
                    <div style="font-size:1.6rem;font-weight:800;color:${color};margin-bottom:4px">
                        ${p.denomination} <span style="font-size:.9rem">${p.currency}</span>
                    </div>
                    <div style="font-size:.75rem;color:#9ca3af;margin-bottom:8px">${p.category||''}</div>
                    <div style="font-size:.78rem;color:#6b7280">${p.description||''}</div>
                    <div style="margin-top:10px;font-size:.72rem;font-family:monospace;
                                color:#667eea;background:#f0f4ff;padding:3px 8px;
                                border-radius:5px;display:inline-block">${p.productId}</div>
                </div>`;
            }).join('')}
            </div>`;
    } catch(e) {
        cardsEl.innerHTML = `<p style="color:#ef4444">Error: ${e.message}</p>`;
    }
}

// ── REDEEM TAB ────────────────────────────────────────────────────────────────
async function redeemVoucher(event) {
    event.preventDefault();
    const body = {
        productId: document.getElementById('productId').value,
        value: parseInt(document.getElementById('voucherValue').value),
        currency: document.getElementById('currency').value,
        userEmail: document.getElementById('userEmail').value
    };
    try {
        const r = await fetch(`${API_BASE}/vouchers/redeem`, {
            method: 'POST', headers: getAuthHeaders(), body: JSON.stringify(body)
        });
        const d = await r.json();
        showResult('redeemResult', d, !d.success);
        if (d.success) {
            toast(`✅ Voucher redeemed! Code: ${d.data.voucherCode}`, 'success');
            refreshUserList();
        } else {
            toast(`❌ ${d.message}`, 'error');
        }
    } catch(e) { showResult('redeemResult', { error: e.message }, true); }
}

// ── MANAGE POINTS TAB ─────────────────────────────────────────────────────────
async function issuePoints(event) {
    event.preventDefault();
    const userId = document.getElementById('issueUserId').value ||
                   document.getElementById('issueUserSelect').value;
    const points = encodeURIComponent(document.getElementById('issuePoints').value);
    const desc   = encodeURIComponent(document.getElementById('issueDescription').value);
    if (!userId) { toast('Select or enter a user ID.', 'error'); return; }
    try {
        const r = await fetch(
            `${API_BASE}/points/issue?userId=${encodeURIComponent(userId)}&points=${points}&description=${desc}`,
            { method: 'POST', headers: getAuthHeaders() }
        );
        const d = await r.json();
        showResult('issueResult', d, !d.success);
        if (d.success) {
            toast(`✅ Issued ${d.data.pointsIssued} pts. Balance: ${d.data.newBalance}`, 'success');
            refreshUserList();
        }
    } catch(e) { showResult('issueResult', { error: e.message }, true); }
}

async function deductPoints(event) {
    event.preventDefault();
    const body = {
        userId:      document.getElementById('deductUserId').value,
        points:      parseInt(document.getElementById('deductPointsInput').value),
        voucherCode: document.getElementById('voucherCode').value
    };
    const email = document.getElementById('deductEmail').value;
    if (email) body.email = email;
    try {
        const r = await fetch(`${API_BASE}/points/deduct`, {
            method: 'POST', headers: getAuthHeaders(), body: JSON.stringify(body)
        });
        const d = await r.json();
        showResult('deductResult', d, !d.success);
        if (d.success) toast(`✅ Deducted ${body.points} pts.`, 'success');
        else toast(`❌ ${d.message}`, 'error');
    } catch(e) { showResult('deductResult', { error: e.message }, true); }
}

// ── TRANSACTIONS TAB ──────────────────────────────────────────────────────────
async function fetchTransactions(event) {
    event.preventDefault();
    const userId = document.getElementById('transactionUserId').value ||
                   document.getElementById('txnUserSelect').value;
    if (!userId) { toast('Select or enter a user ID.', 'error'); return; }
    try {
        const r = await fetch(`${API_BASE}/users/${encodeURIComponent(userId)}/transactions`, { headers: getAuthHeaders() });
        const d = await r.json();
        showResult('transactionResult', d, !d.success);
    } catch(e) { showResult('transactionResult', { error: e.message }, true); }
}

// ── Helpers ───────────────────────────────────────────────────────────────────
function fmtDate(iso) {
    if (!iso) return '—';
    const d = new Date(iso);
    return `${d.toLocaleDateString()} ${d.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })}`;
}

// ── Init ──────────────────────────────────────────────────────────────────────
window.addEventListener('load', async () => {
    checkAuthentication();
    checkBackendHealth();
    await refreshUserList();
});
