import { api, getToken, setToken } from './api.js';

let user = $state(null);
let ready = $state(false);

export const auth = {
  get user() {
    return user;
  },
  get ready() {
    return ready;
  },
  get isAdmin() {
    return user?.role === 'ADMIN';
  },

  async init() {
    if (getToken()) {
      try {
        user = await api.get('/auth/me');
      } catch {
        setToken(null);
      }
    }
    ready = true;
  },

  async login(email, password) {
    const data = await api.post('/auth/login', { email, password });
    setToken(data.token);
    user = data.user;
  },

  async register(displayName, email, password) {
    const data = await api.post('/auth/register', { displayName, email, password });
    setToken(data.token);
    user = data.user;
  },

  logout() {
    setToken(null);
    user = null;
  },
};
