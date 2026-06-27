/**
 * app.js — Asteroid Tracking & Alert System
 * Pure Vanilla JavaScript — no external libraries.
 * Communicates with the Java backend REST API.
 * Supports role-based UI: admin sees full controls, analyst is read-only.
 */

const API_BASE = '';

// ─────────────────────────────────────────────────────────────
// Auth helpers
// ─────────────────────────────────────────────────────────────

const SESSION_KEY = 'atas_user';

function getSession() {
  try { return JSON.parse(sessionStorage.getItem(SESSION_KEY)); }
  catch (e) { return null; }
}

function isAdmin() {
  const s = getSession();
  return s && s.role === 'admin';
}

function requireLogin() {
  const session = getSession();
  if (!session || !session.token) {
    window.location.href = '/login.html';
    return null;
  }
  return session;
}

function authHeaders() {
  const s = getSession();
  return {
    'Content-Type':  'application/json',
    'Authorization': s ? 'Bearer ' + s.token : ''
  };
}

async function logout() {
  const s = getSession();
  if (s && s.token) {
    try {
      await fetch(API_BASE + '/api/logout', {
        method: 'POST',
        headers: { 'Authorization': 'Bearer ' + s.token }
      });
    } catch (_) {}
  }
  sessionStorage.removeItem(SESSION_KEY);
  window.location.href = '/login.html';
}

// ─────────────────────────────────────────────────────────────
// Role-based UI helpers
// ─────────────────────────────────────────────────────────────

/**
 * Apply role-based visibility to the UI.
 * Called once on page load after we know the user's role.
 */
function applyRoleUI() {
  if (isAdmin()) return;   // admins see everything — nothing to hide

  // Hide the Add Asteroid button
  const addBtn = document.getElementById('addAsteroidBtn');
  if (addBtn) addBtn.style.display = 'none';

  // Hide the entire Add/Edit form card
  const formCard = document.getElementById('formCard');
  if (formCard) formCard.style.display = 'none';

  // Show read-only notice in the asteroid section
  const notice = document.getElementById('analystNotice');
  if (notice) notice.style.display = 'block';
}

/**
 * Build the action buttons for a table row.
 * Admin: Info + Edit + Alert + Delete
 * Analyst: Info only
 */
function buildActionButtons(a) {
  const infoBtn = `<button class="btn-sm" onclick='showDetails(${JSON.stringify(a)})'>Info</button>`;

  if (!isAdmin()) return `<div class="actions">${infoBtn}</div>`;

  return `
    <div class="actions">
      ${infoBtn}
      <button class="btn-sm btn-secondary" onclick='showEditForm(${JSON.stringify(a)})'>Edit</button>
      <button class="btn-sm" onclick='generateAlert("${a.asteroidId}")' style="background:var(--medium)">Alert</button>
      <button class="btn-sm btn-danger" onclick='deleteAsteroid("${a.asteroidId}","${escHtml(a.name)}")'>Del</button>
    </div>`;
}

// ─────────────────────────────────────────────────────────────
// Data loading
// ─────────────────────────────────────────────────────────────

async function loadAsteroids() {
  try {
    const res = await fetch(API_BASE + '/api/asteroids', { headers: authHeaders() });
    if (res.status === 401) { window.location.href = '/login.html'; return; }
    const data = await res.json();
    renderAsteroidTable(data);
    updateStats(data);
  } catch (err) {
    document.getElementById('asteroidList').innerHTML =
      '<p class="placeholder" style="color:var(--critical)">Error connecting to server.</p>';
  }
}

async function loadAlerts() {
  try {
    const res = await fetch(API_BASE + '/api/alerts', { headers: authHeaders() });
    if (res.status === 401) { window.location.href = '/login.html'; return; }
    const data = await res.json();
    renderAlerts(data);
  } catch (err) {
    document.getElementById('alertList').innerHTML =
      '<p class="placeholder" style="color:var(--critical)">Error loading alerts.</p>';
  }
}

// ─────────────────────────────────────────────────────────────
// Search
// ─────────────────────────────────────────────────────────────

async function searchAsteroid() {
  const keyword = document.getElementById('searchInput').value.trim();
  if (!keyword) { loadAsteroids(); return; }

  try {
    const res = await fetch(
      API_BASE + '/api/asteroids/search?name=' + encodeURIComponent(keyword),
      { headers: authHeaders() }
    );
    const data = await res.json();
    renderAsteroidTable(data);

    const resultDiv = document.getElementById('searchResult');
    resultDiv.innerHTML = data.length === 0
      ? '<span style="color:var(--muted)">No asteroids found for "' + escHtml(keyword) + '".</span>'
      : '<span style="color:var(--low)">' + data.length + ' result(s) found.</span>';
  } catch (err) {
    showMsg('searchResult', 'Search failed.', false);
  }
}

document.getElementById('searchInput').addEventListener('keydown', function(e) {
  if (e.key === 'Enter') searchAsteroid();
});

// ─────────────────────────────────────────────────────────────
// Form — Add / Update  (admin only — analyst never sees these)
// ─────────────────────────────────────────────────────────────

function showAddForm() {
  resetForm();
  document.getElementById('formCard').scrollIntoView({ behavior: 'smooth' });
}

function showEditForm(asteroid) {
  document.getElementById('formTitle').textContent  = '✎ Edit Asteroid';
  document.getElementById('submitBtn').textContent  = 'Update Asteroid';
  document.getElementById('editId').value           = asteroid.asteroidId;
  document.getElementById('fName').value            = asteroid.name;
  document.getElementById('fDiameter').value        = asteroid.diameter;
  document.getElementById('fVelocity').value        = asteroid.velocity;
  document.getElementById('fDistance').value        = asteroid.distanceFromEarth;
  document.getElementById('formCard').scrollIntoView({ behavior: 'smooth' });
}

function resetForm() {
  document.getElementById('formTitle').textContent = '✚ Add New Asteroid';
  document.getElementById('submitBtn').textContent = 'Add Asteroid';
  document.getElementById('editId').value          = '';
  document.getElementById('asteroidForm').reset();
  document.getElementById('formMsg').innerHTML     = '';
}

async function submitForm(event) {
  event.preventDefault();
  if (!isAdmin()) { alert('Insufficient permissions.'); return; }

  const editId  = document.getElementById('editId').value.trim();
  const payload = {
    name:              document.getElementById('fName').value.trim(),
    diameter:          parseFloat(document.getElementById('fDiameter').value),
    velocity:          parseFloat(document.getElementById('fVelocity').value),
    distanceFromEarth: parseFloat(document.getElementById('fDistance').value)
  };

  try {
    let res;
    if (editId) {
      res = await fetch(API_BASE + '/api/asteroids/' + editId, {
        method: 'PUT', headers: authHeaders(), body: JSON.stringify(payload)
      });
    } else {
      res = await fetch(API_BASE + '/api/asteroids', {
        method: 'POST', headers: authHeaders(), body: JSON.stringify(payload)
      });
    }

    if (res.ok) {
      showMsg('formMsg', editId ? 'Asteroid updated!' : 'Asteroid added!', true);
      resetForm();
      loadAsteroids();
      loadAlerts();
    } else {
      const err = await res.json();
      showMsg('formMsg', 'Error: ' + (err.error || res.status), false);
    }
  } catch (err) {
    showMsg('formMsg', 'Network error: ' + err.message, false);
  }
}

// ─────────────────────────────────────────────────────────────
// Delete (admin only)
// ─────────────────────────────────────────────────────────────

async function deleteAsteroid(asteroidId, name) {
  if (!isAdmin()) { alert('Insufficient permissions.'); return; }
  if (!confirm('Delete asteroid "' + name + '"?')) return;

  try {
    const res = await fetch(API_BASE + '/api/asteroids/' + asteroidId, {
      method: 'DELETE', headers: authHeaders()
    });
    if (res.ok) { loadAsteroids(); }
    else { alert('Failed to delete asteroid.'); }
  } catch (err) {
    alert('Network error: ' + err.message);
  }
}

// ─────────────────────────────────────────────────────────────
// Generate Alert (admin only)
// ─────────────────────────────────────────────────────────────

async function generateAlert(asteroidId) {
  if (!isAdmin()) { alert('Insufficient permissions.'); return; }

  try {
    const res = await fetch(API_BASE + '/api/alerts', {
      method: 'POST', headers: authHeaders(),
      body: JSON.stringify({ asteroidId: asteroidId })
    });
    if (res.ok) { loadAlerts(); }
    else { alert('Failed to generate alert.'); }
  } catch (err) {
    alert('Network error: ' + err.message);
  }
}

// ─────────────────────────────────────────────────────────────
// Details Modal
// ─────────────────────────────────────────────────────────────

function showDetails(asteroid) {
  document.getElementById('modalTitle').textContent = '▷ ' + asteroid.name;
  document.getElementById('modalBody').innerHTML = `
    <div class="detail-row"><span class="detail-label">ID</span><span>${escHtml(asteroid.asteroidId)}</span></div>
    <div class="detail-row"><span class="detail-label">Name</span><span>${escHtml(asteroid.name)}</span></div>
    <div class="detail-row"><span class="detail-label">Diameter</span><span>${asteroid.diameter.toLocaleString()} km</span></div>
    <div class="detail-row"><span class="detail-label">Velocity</span><span>${asteroid.velocity} km/s</span></div>
    <div class="detail-row"><span class="detail-label">Distance from Earth</span><span>${asteroid.distanceFromEarth.toLocaleString()} km</span></div>
    <div class="detail-row"><span class="detail-label">Threat Level</span><span><span class="badge badge-${asteroid.threatLevel}">${asteroid.threatLevel}</span></span></div>
    <div class="detail-row"><span class="detail-label">Status</span><span>${escHtml(asteroid.status)}</span></div>
  `;
  document.getElementById('modal').classList.add('open');
}

function closeModal() {
  document.getElementById('modal').classList.remove('open');
}

// ─────────────────────────────────────────────────────────────
// Rendering
// ─────────────────────────────────────────────────────────────

function renderAsteroidTable(asteroids) {
  const container = document.getElementById('asteroidList');
  if (!asteroids || asteroids.length === 0) {
    container.innerHTML = '<p class="placeholder">No asteroids found.</p>';
    return;
  }

  let html = `
    <table>
      <thead>
        <tr>
          <th>Name</th>
          <th>Distance (km)</th>
          <th>Diameter (km)</th>
          <th>Velocity (km/s)</th>
          <th>Threat</th>
          <th>Status</th>
          <th>Actions</th>
        </tr>
      </thead>
      <tbody>
  `;

  for (const a of asteroids) {
    html += `
      <tr>
        <td><strong>${escHtml(a.name)}</strong></td>
        <td>${a.distanceFromEarth.toLocaleString()}</td>
        <td>${a.diameter.toLocaleString()}</td>
        <td>${a.velocity}</td>
        <td><span class="badge badge-${a.threatLevel}">${a.threatLevel}</span></td>
        <td>${escHtml(a.status)}</td>
        <td>${buildActionButtons(a)}</td>
      </tr>
    `;
  }

  html += '</tbody></table>';
  container.innerHTML = html;
}

function renderAlerts(alerts) {
  const container = document.getElementById('alertList');
  if (!alerts || alerts.length === 0) {
    container.innerHTML = '<p class="placeholder">No alerts yet.</p>';
    return;
  }

  let html = '';
  for (const a of [...alerts].reverse()) {
    html += `
      <div class="alert-item ${a.severity}">
        <div class="alert-header">
          <span class="badge badge-${a.severity}">${a.severity}</span>
          <strong>${escHtml(a.asteroidName)}</strong>
          <span class="alert-time">${escHtml(a.alertTime)}</span>
        </div>
        <div class="alert-msg">${escHtml(a.alertMessage)}</div>
      </div>
    `;
  }
  container.innerHTML = html;
}

function updateStats(asteroids) {
  document.getElementById('totalCount').textContent    = asteroids.length;
  document.getElementById('criticalCount').textContent = asteroids.filter(a => a.threatLevel === 'CRITICAL').length;
  document.getElementById('highCount').textContent     = asteroids.filter(a => a.threatLevel === 'HIGH').length;
  document.getElementById('mediumCount').textContent   = asteroids.filter(a => a.threatLevel === 'MEDIUM').length;
  document.getElementById('lowCount').textContent      = asteroids.filter(a => a.threatLevel === 'LOW').length;
}

// ─────────────────────────────────────────────────────────────
// Utility
// ─────────────────────────────────────────────────────────────

function showMsg(elementId, msg, ok) {
  const el = document.getElementById(elementId);
  el.innerHTML = '<span class="' + (ok ? 'msg-ok' : 'msg-err') + '">' + escHtml(msg) + '</span>';
  setTimeout(() => { el.innerHTML = ''; }, 4000);
}

function escHtml(str) {
  if (str === null || str === undefined) return '';
  return String(str)
    .replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;')
    .replace(/"/g, '&quot;').replace(/'/g, '&#39;');
}

// ─────────────────────────────────────────────────────────────
// Boot
// ─────────────────────────────────────────────────────────────

window.addEventListener('DOMContentLoaded', function () {
  const session = requireLogin();
  if (!session) return;

  // Show username + role in header
  document.getElementById('userLabel').textContent =
    '👤 ' + session.username + ' (' + session.role + ')';

  // Apply role-based UI restrictions
  applyRoleUI();

  loadAsteroids();
  loadAlerts();
});
