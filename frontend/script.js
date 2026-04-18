const API_BASE   = 'http://localhost:8080/api/rewards';
const ADMIN_API  = 'http://localhost:8080/api/admin';
const AUTH_API   = 'http://localhost:8080/api/auth';

// ── Auth ─────────────────────────────────────────────────────────────────────
function getAuthToken() { return localStorage.getItem('jwt_token'); }

function getAuthHeaders() {
    return {
        'Content-Type': 'application/json',
        'Authorization': 'Bearer ' + getAuthToken()
    };
}

function checkAuthentication() {
    const token = getAuthToken();
    if (!token) { window.location.href = 'login.html'; return; }
    fetch(AUTH_API + '/validate', { headers: { 'Authorization': 'Bearer ' + token } })
        .then(function(r) {
            if (!r.ok) { localStorage.clear(); window.location.href = 'login.html'; }
            else {
                var u = localStorage.getItem('username');
                if (u) document.getElementById('userInfo').textContent = 'Welcome, ' + u;
            }
        })
        .catch(function() { window.location.href = 'login.html'; });
}

function logout() { localStorage.clear(); window.location.href = 'login.html'; }

// ── Health ───────────────────────────────────────────────────────────────────
function checkBackendHealth() {
    fetch(API_BASE + '/health', { headers: getAuthHeaders() })
        .then(function(r) { return r.json(); })
        .then(function(d) {
            document.getElementById('statusIndicator').classList.add('online');
            var mode = (d.data && d.data.mode) ? d.data.mode.toUpperCase() : 'UNKNOWN';
            document.getElementById('statusText').textContent = 'Connected — mode: ' + mode;
        })
        .catch(function() {
            document.getElementById('statusIndicator').classList.add('offline');
            document.getElementById('statusText').textContent = 'Backend offline';
        });
}

// ── Tabs ──────────────────────────────────────────────────────────────────────
function showTab(tabName, event) {
    document.querySelectorAll('.tab-content').forEach(function(t) { t.classList.remove('active'); });
    document.querySelectorAll('.tab-btn').forEach(function(b) { b.classList.remove('active'); });
    document.getElementById(tabName).classList.add('active');
    if (event && event.target) event.target.classList.add('active');
    if (tabName === 'catalog') fetchVoucherCatalog();
}

// ── Toast ─────────────────────────────────────────────────────────────────────
function toast(msg, type) {
    var el = document.getElementById('toast');
    el.textContent = msg;
    el.className = 'toast ' + (type || 'success') + ' show';
    setTimeout(function() { el.className = 'toast'; }, 3500);
}

// ── Result box ────────────────────────────────────────────────────────────────
function showResult(id, data, isError) {
    var box = document.getElementById(id);
    box.style.display = 'block';
    box.innerHTML = '<pre>' + JSON.stringify(data, null, 2) + '</pre>';
    box.className = 'result-box ' + (isError ? 'result-error' : 'result-success');
    box.scrollIntoView({ behavior: 'smooth', block: 'nearest' });
}

// ── Load users into all dropdowns ─────────────────────────────────────────────
function refreshUserList() {
    return fetch(ADMIN_API + '/users', { headers: getAuthHeaders() })
        .then(function(r) { return r.json(); })
        .then(function(json) {
            var users = json.data || [];
            var selects = ['profileUserSelect', 'issueUserSelect', 'redeemUserSelect', 'txnUserSelect'];
            selects.forEach(function(id) {
                var sel = document.getElementById(id);
                var current = sel.value;
                sel.innerHTML = '<option value="">— pick a user —</option>';
                users.forEach(function(u) {
                    var opt = document.createElement('option');
                    opt.value = u.externalId;
                    opt.dataset.email = u.email || u.externalId;
                    opt.textContent = u.externalId + ' (' + u.availablePoints + ' pts)';
                    sel.appendChild(opt);
                });
                if (current) sel.value = current;
            });
            if (users.length === 0) {
                toast('No users found. Create one in DB Admin.', 'error');
            }
            return users;
        })
        .catch(function(e) { console.error('refreshUserList failed:', e); return []; });
}

// ── USER PROFILE ──────────────────────────────────────────────────────────────
function loadUserProfile() {
    var userId = document.getElementById('profileUserSelect').value;
    if (!userId) {
        document.getElementById('profileContent').style.display = 'none';
        document.getElementById('profileEmpty').style.display   = 'block';
        return;
    }
    document.getElementById('profileEmpty').style.display   = 'none';
    document.getElementById('profileContent').style.display = 'block';

    // load balance + full detail in parallel
    Promise.all([
        fetch(API_BASE + '/users/' + encodeURIComponent(userId) + '/balance', { headers: getAuthHeaders() }).then(function(r){ return r.json(); }),
        fetch(ADMIN_API + '/users/' + encodeURIComponent(userId), { headers: getAuthHeaders() }).then(function(r){ return r.json(); })
    ]).then(function(results) {
        var balData    = results[0].data || {};
        var detailData = results[1].data || {};

        document.getElementById('bc-available').textContent = (balData.availablePoints || 0).toLocaleString();
        document.getElementById('bc-redeemed').textContent  = (balData.redeemedPoints  || 0).toLocaleString();
        document.getElementById('bc-total').textContent     = (balData.totalPoints      || 0).toLocaleString();

        renderGiftCards(detailData.redemptions || []);
        renderMiniTxns(detailData.transactions || []);
    }).catch(function(e) { toast('Failed to load profile: ' + e.message, 'error'); });
}

function renderGiftCards(redemptions) {
    var grid = document.getElementById('giftCardsGrid');
    if (!redemptions.length) {
        grid.innerHTML = '<div class="empty-state"><div class="es-icon">🎫</div>No gift cards redeemed yet.</div>';
        return;
    }
    grid.innerHTML = redemptions.slice(0, 12).map(function(r) {
        return '<div class="gift-card">'
            + '<span class="gc-status ' + r.status.toLowerCase() + '">' + r.status + '</span>'
            + '<div class="gc-product">' + (r.productName || r.productId) + '</div>'
            + '<div class="gc-code">' + (r.voucherCode || '—') + '</div>'
            + '<div class="gc-points">🪙 ' + r.pointsUsed + ' points used</div>'
            + '<div class="gc-points" style="margin-top:3px;font-size:.72rem;color:#aaa">' + fmtDate(r.createdAt) + '</div>'
            + '</div>';
    }).join('');
}

function renderMiniTxns(transactions) {
    var list = document.getElementById('miniTxnList');
    if (!transactions.length) {
        list.innerHTML = '<div class="empty-state"><div class="es-icon">📋</div>No transactions yet.</div>';
        return;
    }
    list.innerHTML = transactions.slice(0, 10).map(function(t) {
        var isIssue  = t.type === 'ISSUE';
        var isDeduct = t.type === 'DEDUCT';
        var pts = (isIssue ? '+' : '−') + t.points;
        var cls = isIssue ? 'pos' : (isDeduct ? 'neg' : 'neu');
        var bc  = t.type.toLowerCase();
        return '<div class="mini-txn">'
            + '<span class="txn-badge ' + bc + '">' + t.type + '</span>'
            + '<span class="txn-pts ' + cls + '">' + pts + ' pts</span>'
            + '<span class="txn-desc">' + (t.description || '—') + '</span>'
            + '<span class="txn-time">' + fmtDate(t.createdAt) + '</span>'
            + '</div>';
    }).join('');
}

function doQuickIssue() {
    var userId = document.getElementById('profileUserSelect').value;
    var points = parseInt(document.getElementById('quickIssuePoints').value);
    var desc   = document.getElementById('quickIssueDesc').value.trim();
    if (!userId) { toast('Select a user first.', 'error'); return; }
    if (!points || points < 1) { toast('Enter a valid points amount.', 'error'); return; }
    if (!desc)   { toast('Enter a description.', 'error'); return; }

    fetch(API_BASE + '/points/issue?userId=' + encodeURIComponent(userId)
            + '&points=' + points + '&description=' + encodeURIComponent(desc),
        { method: 'POST', headers: getAuthHeaders() })
        .then(function(r){ return r.json(); })
        .then(function(d) {
            if (d.success) {
                toast('✅ Issued ' + points + ' pts. New balance: ' + d.data.newBalance, 'success');
                document.getElementById('quickIssuePoints').value = '';
                document.getElementById('quickIssueDesc').value   = '';
                loadUserProfile();
                refreshUserList();
            } else { toast('❌ ' + d.message, 'error'); }
        })
        .catch(function(e){ toast('Error: ' + e.message, 'error'); });
}

function doWithdraw() {
    var userId = document.getElementById('profileUserSelect').value;
    var points = parseInt(document.getElementById('withdrawPoints').value);
    var ref    = document.getElementById('withdrawRef').value.trim();
    if (!userId) { toast('Select a user first.', 'error'); return; }
    if (!points || points < 1) { toast('Enter valid points.', 'error'); return; }
    if (!ref)    { toast('Enter a reference/voucher code.', 'error'); return; }

    fetch(API_BASE + '/points/deduct', {
        method: 'POST',
        headers: getAuthHeaders(),
        body: JSON.stringify({ userId: userId, points: points, voucherCode: ref })
    })
    .then(function(r){ return r.json(); })
    .then(function(d) {
        if (d.success) {
            toast('✅ Withdrawn ' + points + ' pts. New balance: ' + d.data.newBalance, 'success');
            document.getElementById('withdrawPoints').value = '';
            document.getElementById('withdrawRef').value    = '';
            loadUserProfile();
            refreshUserList();
        } else { toast('❌ ' + d.message, 'error'); }
    })
    .catch(function(e){ toast('Error: ' + e.message, 'error'); });
}

// ── VOUCHER CATALOG ──────────────────────────────────────────────────────────
function fetchVoucherCatalog() {
    var cardsEl = document.getElementById('catalogCards');
    cardsEl.innerHTML = '<p style="color:#9ca3af;padding:20px">Loading catalog…</p>';

    fetch(API_BASE + '/vouchers/catalog', { headers: getAuthHeaders() })
        .then(function(r){ return r.json(); })
        .then(function(d) {
            var products = (d.data && d.data.products) ? d.data.products : [];
            var colorMap = {
                'Shopping':'#3b82f6','Food & Dining':'#f59e0b','Entertainment':'#8b5cf6',
                'Travel':'#10b981','Healthcare':'#ef4444','Fashion':'#ec4899'
            };
            var cards = products.map(function(p) {
                var color = colorMap[p.category] || '#667eea';
                return '<div style="border:1px solid #e8e8e8;border-radius:12px;padding:18px;'
                    + 'border-top:4px solid ' + color + ';background:#fff">'
                    + '<div style="font-weight:700;margin-bottom:6px">' + p.productName + '</div>'
                    + '<div style="font-size:1.6rem;font-weight:800;color:' + color + ';margin-bottom:4px">'
                    + p.denomination + ' <span style="font-size:.9rem">' + p.currency + '</span></div>'
                    + '<div style="font-size:.75rem;color:#9ca3af;margin-bottom:6px">' + (p.category || '') + '</div>'
                    + '<div style="font-size:.78rem;color:#6b7280;margin-bottom:10px">' + (p.description || '') + '</div>'
                    + '<div style="font-size:.72rem;font-family:monospace;color:#667eea;'
                    + 'background:#f0f4ff;padding:3px 8px;border-radius:5px;display:inline-block;cursor:pointer" '
                    + 'onclick="prefillRedeem(\'' + p.productId + '\',' + p.denomination + ',\'' + p.currency + '\')" '
                    + 'title="Click to prefill Redeem tab">' + p.productId + '</div>'
                    + '</div>';
            }).join('');

            cardsEl.innerHTML = '<div style="margin-bottom:12px;color:#6b7280;font-size:.9rem">'
                + products.length + ' vouchers · click a product ID to prefill the Redeem tab</div>'
                + '<div style="display:grid;grid-template-columns:repeat(auto-fill,minmax(200px,1fr));gap:14px">'
                + cards + '</div>';
        })
        .catch(function(e) {
            cardsEl.innerHTML = '<p style="color:#ef4444">Error loading catalog: ' + e.message + '</p>';
        });
}

function toggleAddVoucherPanel() {
    var panel = document.getElementById('addVoucherPanel');
    panel.classList.toggle('open');
}

function submitAddVoucher() {
    var productId   = document.getElementById('avId').value.trim();
    var productName = document.getElementById('avName').value.trim();
    var denomination= parseInt(document.getElementById('avDenom').value);
    var currency    = document.getElementById('avCurrency').value;
    var category    = document.getElementById('avCat').value.trim() || null;
    var description = document.getElementById('avDesc').value.trim() || null;

    if (!productId || !productName || !denomination || denomination < 1) {
        toast('Product ID, Name and Denomination are required.', 'error');
        return;
    }

    fetch(ADMIN_API + '/catalog', {
        method: 'POST',
        headers: getAuthHeaders(),
        body: JSON.stringify({ productId: productId, productName: productName,
            denomination: denomination, currency: currency,
            category: category, description: description })
    })
    .then(function(r){ return r.json(); })
    .then(function(d) {
        if (d.success) {
            toast('✅ "' + productName + '" added to catalog!', 'success');
            document.getElementById('avId').value    = '';
            document.getElementById('avName').value  = '';
            document.getElementById('avDenom').value = '';
            document.getElementById('avCat').value   = '';
            document.getElementById('avDesc').value  = '';
            toggleAddVoucherPanel();
            fetchVoucherCatalog();
        } else { toast('❌ ' + d.message, 'error'); }
    })
    .catch(function(e){ toast('Error: ' + e.message, 'error'); });
}

// click product ID in catalog → prefill redeem tab
function prefillRedeem(productId, denomination, currency) {
    document.getElementById('redeemProductId').value = productId;
    document.getElementById('redeemValue').value     = denomination;
    document.getElementById('redeemCurrency').value  = currency;
    // switch to redeem tab
    document.querySelectorAll('.tab-content').forEach(function(t){ t.classList.remove('active'); });
    document.querySelectorAll('.tab-btn').forEach(function(b){ b.classList.remove('active'); });
    document.getElementById('redeem').classList.add('active');
    document.querySelectorAll('.tab-btn')[2].classList.add('active');
    toast('Prefilled: ' + productId + ' (' + denomination + ' ' + currency + ')', 'success');
}

// ── REDEEM ────────────────────────────────────────────────────────────────────
function redeemVoucher(event) {
    event.preventDefault();
    var body = {
        productId: document.getElementById('redeemProductId').value,
        value:     parseInt(document.getElementById('redeemValue').value),
        currency:  document.getElementById('redeemCurrency').value,
        userEmail: document.getElementById('redeemUserEmail').value
    };
    fetch(API_BASE + '/vouchers/redeem', {
        method: 'POST', headers: getAuthHeaders(), body: JSON.stringify(body)
    })
    .then(function(r){ return r.json(); })
    .then(function(d) {
        showResult('redeemResult', d, !d.success);
        if (d.success) {
            toast('✅ Voucher redeemed! Code: ' + d.data.voucherCode, 'success');
            refreshUserList();
        } else { toast('❌ ' + d.message, 'error'); }
    })
    .catch(function(e){ showResult('redeemResult', { error: e.message }, true); });
}

// ── MANAGE POINTS ─────────────────────────────────────────────────────────────
function submitIssuePoints(event) {
    event.preventDefault();
    var userId = document.getElementById('issueUserSelect').value
              || document.getElementById('issueUserIdInput').value.trim();
    var points = parseInt(document.getElementById('issuePointsAmt').value);
    var desc   = document.getElementById('issueDesc').value.trim();
    if (!userId) { toast('Select or enter a user ID.', 'error'); return; }
    if (!points || points < 1) { toast('Enter valid points.', 'error'); return; }

    fetch(API_BASE + '/points/issue?userId=' + encodeURIComponent(userId)
            + '&points=' + points + '&description=' + encodeURIComponent(desc),
        { method: 'POST', headers: getAuthHeaders() })
        .then(function(r){ return r.json(); })
        .then(function(d) {
            showResult('issueResult', d, !d.success);
            if (d.success) {
                toast('✅ Issued ' + points + ' pts. Balance: ' + d.data.newBalance, 'success');
                refreshUserList();
            } else { toast('❌ ' + d.message, 'error'); }
        })
        .catch(function(e){ showResult('issueResult', { error: e.message }, true); });
}

function submitDeductPoints(event) {
    event.preventDefault();
    var body = {
        userId:      document.getElementById('deductUserIdInput').value,
        points:      parseInt(document.getElementById('deductPointsAmt').value),
        voucherCode: document.getElementById('deductVoucherCode').value
    };
    var email = document.getElementById('deductEmail').value;
    if (email) body.email = email;

    fetch(API_BASE + '/points/deduct', {
        method: 'POST', headers: getAuthHeaders(), body: JSON.stringify(body)
    })
    .then(function(r){ return r.json(); })
    .then(function(d) {
        showResult('deductResult', d, !d.success);
        if (d.success) { toast('✅ Deducted ' + body.points + ' pts.', 'success'); refreshUserList(); }
        else { toast('❌ ' + d.message, 'error'); }
    })
    .catch(function(e){ showResult('deductResult', { error: e.message }, true); });
}

// ── TRANSACTIONS ──────────────────────────────────────────────────────────────
function submitFetchTransactions(event) {
    event.preventDefault();
    var userId = document.getElementById('txnUserSelect').value
              || document.getElementById('txnUserIdInput').value.trim();
    if (!userId) { toast('Select or enter a user ID.', 'error'); return; }

    fetch(API_BASE + '/users/' + encodeURIComponent(userId) + '/transactions',
        { headers: getAuthHeaders() })
        .then(function(r){ return r.json(); })
        .then(function(d){ showResult('transactionResult', d, !d.success); })
        .catch(function(e){ showResult('transactionResult', { error: e.message }, true); });
}

// ── Helpers ───────────────────────────────────────────────────────────────────
function fmtDate(iso) {
    if (!iso) return '—';
    var d = new Date(iso);
    return d.toLocaleDateString() + ' ' + d.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });
}

// ── Wiring: redeem user select → auto-fill email ──────────────────────────────
document.addEventListener('DOMContentLoaded', function() {
    document.getElementById('redeemUserSelect').addEventListener('change', function() {
        var opt = this.options[this.selectedIndex];
        document.getElementById('redeemUserEmail').value = opt.dataset.email || this.value;
    });
    document.getElementById('issueUserSelect').addEventListener('change', function() {
        document.getElementById('issueUserIdInput').value = this.value;
    });
});

// ── Init ──────────────────────────────────────────────────────────────────────
window.addEventListener('load', function() {
    checkAuthentication();
    checkBackendHealth();
    refreshUserList();
    fetchVoucherCatalog(); // preload catalog for fast tab switch
});
