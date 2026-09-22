/**
 * FinTrack Authentication & User Session Helper
 */

const Auth = {
  isAuthenticated() {
    return !!API.getToken();
  },

  requireAuth() {
    if (!this.isAuthenticated()) {
      window.location.href = 'login.html';
      return false;
    }
    return true;
  },

  redirectIfAuthenticated() {
    if (this.isAuthenticated()) {
      window.location.href = 'dashboard.html';
    }
  },

  async login(email, password) {
    const res = await API.post('/auth/login', { email, password });
    if (res && res.data && res.data.token) {
      API.setAuth(res.data.token, {
        id: res.data.userId,
        name: res.data.name,
        email: res.data.email,
      });
      return res.data;
    }
    throw new Error('Authentication response did not contain token');
  },

  async register(name, email, password, confirmPassword) {
    const res = await API.post('/auth/register', {
      name,
      email,
      password,
      confirmPassword,
    });
    if (res && res.data && res.data.token) {
      API.setAuth(res.data.token, {
        id: res.data.userId,
        name: res.data.name,
        email: res.data.email,
      });
      return res.data;
    }
    return res;
  },

  logout() {
    API.clearAuth();
    window.location.href = 'login.html?logout=true';
  },

  async initNavbar() {
    let user = API.getUser();
    const userDisplay = document.getElementById('navbar-user-display');

    const renderBadge = (userData) => {
      if (userDisplay && userData) {
        userDisplay.innerHTML = `
          <div class="user-badge d-flex align-items-center gap-2 bg-light px-3 py-1 rounded-pill border">
            <i class="bi bi-person-circle text-primary fs-5"></i>
            <span class="fw-semibold text-dark small">${escapeHtml(userData.name || 'User')}</span>
          </div>
        `;
      }
    };

    if (user) {
      renderBadge(user);
    }

    if (this.isAuthenticated()) {
      try {
        const res = await API.get('/auth/me');
        if (res && res.data) {
          user = res.data;
          API.setUser(user);
          renderBadge(user);
        }
      } catch (err) {
        if (err.status === 401) {
          this.logout();
        }
      }
    }

    const logoutBtn = document.getElementById('navbar-logout-btn');
    if (logoutBtn) {
      logoutBtn.addEventListener('click', (e) => {
        e.preventDefault();
        Auth.logout();
      });
    }
  }
};

document.addEventListener('DOMContentLoaded', () => {
  Auth.initNavbar();
});
