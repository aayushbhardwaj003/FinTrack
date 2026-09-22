/**
 * FinTrack Authentication Helper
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

  initNavbar() {
    const user = API.getUser();
    const userDisplay = document.getElementById('navbar-user-display');
    if (userDisplay && user) {
      userDisplay.innerHTML = `
        <div class="user-badge">
          <i class="bi bi-person-circle text-primary"></i>
          <span>${escapeHtml(user.name)}</span>
        </div>
      `;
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
  // If navbar exists on the page, initialize user badge
  Auth.initNavbar();
});
