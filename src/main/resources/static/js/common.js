/**
 * common.js — shared utilities used by every page.
 * Loaded before page-specific scripts in every HTML file.
 */

/**
 * Fetch wrapper. Automatically sets Content-Type for mutating requests.
 * Always sends/receives JSON.
 */
async function apiFetch(url, options = {}) {
  const method = (options.method || 'GET').toUpperCase();
  const headers = { ...options.headers };
  const bodyMethods = ['POST', 'PUT', 'PATCH'];
  if (bodyMethods.includes(method) || options.body) {
    headers['Content-Type'] = 'application/json';
  }
  const res = await fetch(url, { ...options, headers });
  return res;
}

/**
 * Reads ?success= and ?error= URL params and injects Bootstrap alerts
 * into the element with id="alerts".
 */
function showFlashMessages() {
  const params = new URLSearchParams(window.location.search);
  const container = document.getElementById('alerts');
  if (!container) return;
  let html = '';
  if (params.get('success')) {
    html += `<div class="alert alert-success alert-dismissible fade show" role="alert">
      ${escapeHtml(params.get('success'))}
      <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
    </div>`;
  }
  if (params.get('error')) {
    html += `<div class="alert alert-danger alert-dismissible fade show" role="alert">
      ${escapeHtml(params.get('error'))}
      <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
    </div>`;
  }
  container.innerHTML = html;
}

/** Escape HTML special chars to prevent XSS when injecting user data into the DOM. */
function escapeHtml(str) {
  if (str == null) return '';
  return String(str)
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/"/g, '&quot;')
    .replace(/'/g, '&#039;');
}

/** Truncate a string with ellipsis. */
function truncate(str, max = 55) {
  if (!str) return '';
  return str.length > max ? str.slice(0, max) + '…' : str;
}

/** Format an ISO date string to a human-readable form. */
function formatDate(iso) {
  if (!iso) return '—';
  const d = new Date(iso);
  return d.toLocaleDateString('en-IN', { year: 'numeric', month: 'short', day: '2-digit' })
    + ' ' + d.toLocaleTimeString('en-IN', { hour: '2-digit', minute: '2-digit', hour12: true });
}

/**
 * Renders the navbar based on the /api/auth/me response.
 * Expects a #nav-links-right element in the navbar.
 */
async function initNavbar() {
  try {
    const res = await fetch('/api/auth/me');
    const user = await res.json();
    const right = document.getElementById('nav-links-right');

    if (user.authenticated) {
      if (right) {
        right.innerHTML = `
          <li class="nav-item">
            <span class="nav-welcome">👋 ${escapeHtml(user.name)}</span>
          </li>
          <li class="nav-item">
            <form action="/logout" method="POST" id="logout-form" class="d-inline">
              <button type="submit" class="btn-nav-logout">Logout</button>
            </form>
          </li>
        `;
      }
    } else {
      if (right) {
        right.innerHTML = `
          <li class="nav-item"><a class="nav-link" href="/login">Login</a></li>
          <li class="nav-item"><a class="nav-link" href="/register">Register</a></li>
        `;
      }
    }
    return user;
  } catch (e) {
    console.error('initNavbar failed', e);
    return { authenticated: false };
  }
}

/** Copy text to clipboard and briefly change the button label. */
function copyToClipboard(text, btn) {
  navigator.clipboard.writeText(text).then(() => {
    const orig = btn.textContent;
    btn.textContent = 'Copied!';
    btn.classList.add('copied');
    setTimeout(() => {
      btn.textContent = orig;
      btn.classList.remove('copied');
    }, 1800);
  });
}

/**
 * Renders a Bootstrap pagination component into the given container element.
 * @param {HTMLElement} container
 * @param {Object} paged  — PagedResult from the API (pageNumber, totalPages, totalElements)
 * @param {Function} onPageChange  — callback(newPage)
 */
function renderPagination(container, paged, onPageChange) {
  if (!paged || paged.totalPages <= 1) {
    container.innerHTML = '';
    return;
  }
  const { pageNumber, totalPages, totalElements } = paged;
  const btn = (page, label, disabled, active = false) => `
    <li class="page-item ${disabled ? 'disabled' : ''} ${active ? 'active' : ''}">
      <a class="page-link" href="#" data-page="${page}">${label}</a>
    </li>`;

  container.innerHTML = `
    <nav aria-label="Page navigation">
      <ul class="pagination justify-content-center">
        ${btn(1, '«', pageNumber === 1)}
        ${btn(pageNumber - 1, '‹', pageNumber === 1)}
        ${btn(pageNumber, `Page ${pageNumber} of ${totalPages}`, false, true)}
        ${btn(pageNumber + 1, '›', pageNumber === totalPages)}
        ${btn(totalPages, '»', pageNumber === totalPages)}
      </ul>
      <p class="text-center text-muted" style="font-size:0.8rem;margin-top:0.25rem;">
        ${totalElements} total record${totalElements !== 1 ? 's' : ''}
      </p>
    </nav>`;

  container.querySelectorAll('[data-page]').forEach(link => {
    link.addEventListener('click', e => {
      e.preventDefault();
      const p = parseInt(link.dataset.page);
      if (p >= 1 && p <= totalPages) onPageChange(p);
    });
  });
}
