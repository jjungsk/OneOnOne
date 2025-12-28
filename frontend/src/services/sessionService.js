import { authApi } from '../api/auth';

class SessionService {
  constructor() {
    this.currentUser = null;
    this.loadUserFromStorage();
  }

  loadUserFromStorage() {
    const stored = localStorage.getItem('currentUser');
    if (stored) {
      this.currentUser = JSON.parse(stored);
    }
  }

  async login(emailId) {
    try {
      const response = await authApi.login(emailId);
      if (response.data.success) {
        this.currentUser = response.data.user;
        localStorage.setItem('currentUser', JSON.stringify(this.currentUser));
        return { success: true, user: this.currentUser };
      }
      return { success: false, message: response.data.message };
    } catch (error) {
      return { 
        success: false, 
        message: error.response?.data?.message || '로그인에 실패했습니다.' 
      };
    }
  }

  async logout() {
    try {
      await authApi.logout();
      this.currentUser = null;
      localStorage.removeItem('currentUser');
      return { success: true };
    } catch (error) {
      // 로그아웃 실패해도 로컬 세션은 정리
      this.currentUser = null;
      localStorage.removeItem('currentUser');
      return { success: false };
    }
  }

  async checkSession() {
    try {
      const response = await authApi.getCurrentUser();
      if (response.data.success) {
        this.currentUser = response.data.user;
        localStorage.setItem('currentUser', JSON.stringify(this.currentUser));
        return { success: true, user: this.currentUser };
      }
      return { success: false };
    } catch (error) {
      this.currentUser = null;
      localStorage.removeItem('currentUser');
      return { success: false };
    }
  }

  getCurrentUser() {
    return this.currentUser;
  }

  isLoggedIn() {
    return this.currentUser !== null;
  }
}

export default new SessionService();

