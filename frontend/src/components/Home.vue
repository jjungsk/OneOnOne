<template>
  <div class="home-container">
    <header class="header">
      <div class="header-content">
        <h1 @click="goToHome" class="logo-link">PMDS+ OneOnOne</h1>
        <div class="user-info">
          <div class="user-badge">
            <span class="user-name">{{ currentUser?.name }}</span>
            <span class="user-email">{{ currentUser?.emailId }}</span>
          </div>
          <button @click="handleLogout" class="logout-button">로그아웃</button>
        </div>
      </div>
    </header>
    <main class="main-content">
      <div class="content-grid">
        <div class="welcome-card">
          <div class="welcome-header">
            <h2>환영합니다, {{ currentUser?.name }}님!</h2>
            <p class="subtitle">원하시는 서비스를 선택해주세요</p>
          </div>
          <div class="menu-grid">
            <button @click="handleMenuClick('상시성과')" class="menu-item">
              <span class="menu-icon">📊</span>
              <span class="menu-label">상시성과</span>
            </button>
            <button @click="handleMenuClick('다면피드백')" class="menu-item">
              <span class="menu-icon">💬</span>
              <span class="menu-label">다면피드백</span>
            </button>
            <button @click="handleMenuClick('평가')" class="menu-item">
              <span class="menu-icon">🎯</span>
              <span class="menu-label">평가</span>
            </button>
            <button @click="handleMenuClick('OneOnOne')" class="menu-item">
              <span class="menu-icon">🤝</span>
              <span class="menu-label">OneOnOne</span>
            </button>
          </div>
        </div>
        <div class="calendar-card">
          <Calendar />
        </div>
      </div>
    </main>
  </div>
</template>

<script>
import { ref, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import sessionService from '../services/sessionService';
import Calendar from './Calendar.vue';

export default {
  name: 'Home',
  components: {
    Calendar,
  },
  setup() {
    const router = useRouter();
    const currentUser = ref(sessionService.getCurrentUser());

    const handleLogout = async () => {
      await sessionService.logout();
      router.push('/login');
    };

    const goToHome = () => {
      router.push('/');
    };

    const handleMenuClick = (menuName) => {
      if (menuName === 'OneOnOne') {
        router.push('/oneonone');
      } else {
        // 상시성과, 다면피드백, 평가는 아직 구현되지 않음
        console.log(`${menuName} 기능은 준비 중입니다.`);
      }
    };

    onMounted(async () => {
      // 세션 확인
      const result = await sessionService.checkSession();
      if (!result.success) {
        router.push('/login');
      } else {
        currentUser.value = result.user;
      }
    });

    return {
      currentUser,
      handleLogout,
      goToHome,
      handleMenuClick,
    };
  },
};
</script>

<style scoped>
.home-container {
  min-height: 100vh;
  background: linear-gradient(135deg, #f5f7fa 0%, #e8ecf1 100%);
}

.header {
  background: rgba(255, 255, 255, 0.8);
  backdrop-filter: blur(20px);
  border-bottom: 1px solid rgba(229, 231, 235, 0.8);
  padding: 1.5rem 0;
  position: sticky;
  top: 0;
  z-index: 100;
  box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.05);
}

.header-content {
  max-width: 1400px;
  margin: 0 auto;
  padding: 0 2rem;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header h1 {
  margin: 0;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  font-size: 1.75rem;
  font-weight: 700;
  letter-spacing: -0.5px;
}

.logo-link {
  cursor: pointer;
  transition: opacity 0.3s ease;
}

.logo-link:hover {
  opacity: 0.8;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 1.25rem;
}

.user-badge {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 0.25rem;
}

.user-name {
  font-weight: 600;
  color: #111827;
  font-size: 0.95rem;
}

.user-email {
  color: #6b7280;
  font-size: 0.85rem;
}

.logout-button {
  padding: 0.625rem 1.25rem;
  background: linear-gradient(135deg, #ef4444 0%, #dc2626 100%);
  color: white;
  border: none;
  border-radius: 10px;
  cursor: pointer;
  font-size: 0.875rem;
  font-weight: 600;
  transition: all 0.3s ease;
  box-shadow: 0 2px 8px rgba(239, 68, 68, 0.3);
  letter-spacing: 0.2px;
}

.logout-button:hover {
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(239, 68, 68, 0.4);
}

.logout-button:active {
  transform: translateY(0);
}

.main-content {
  max-width: 1600px;
  margin: 3rem auto;
  padding: 0 2rem;
}

.content-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 2rem;
  align-items: start;
}

.welcome-card {
  background: rgba(255, 255, 255, 0.9);
  backdrop-filter: blur(20px);
  padding: 3rem;
  border-radius: 24px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.1),
              0 0 0 1px rgba(255, 255, 255, 0.5);
  transition: transform 0.3s ease, box-shadow 0.3s ease;
}

.calendar-card {
  position: sticky;
  top: 120px;
}

.welcome-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 25px 70px rgba(0, 0, 0, 0.12),
              0 0 0 1px rgba(255, 255, 255, 0.6);
}

.welcome-header {
  margin-bottom: 2.5rem;
}

.welcome-header h2 {
  margin: 0 0 0.75rem 0;
  color: #111827;
  font-size: 2rem;
  font-weight: 700;
  letter-spacing: -0.5px;
}

.subtitle {
  margin: 0;
  color: #6b7280;
  font-size: 1rem;
  font-weight: 400;
}

.menu-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 1.5rem;
  margin-top: 2rem;
}

.menu-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 1rem;
  padding: 2.5rem 1.5rem;
  background: rgba(255, 255, 255, 0.6);
  backdrop-filter: blur(10px);
  border: 2px solid rgba(102, 126, 234, 0.1);
  border-radius: 20px;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
}

.menu-item:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(102, 126, 234, 0.15);
  border-color: rgba(102, 126, 234, 0.3);
  background: rgba(255, 255, 255, 0.9);
}

.menu-item:active {
  transform: translateY(-2px);
}

.menu-icon {
  font-size: 3.5rem;
  line-height: 1;
  filter: drop-shadow(0 2px 4px rgba(0, 0, 0, 0.1));
  transition: transform 0.3s ease;
}

.menu-item:hover .menu-icon {
  transform: scale(1.1);
}

.menu-label {
  font-size: 1.125rem;
  font-weight: 600;
  color: #111827;
  letter-spacing: 0.3px;
}

@media (max-width: 1200px) {
  .content-grid {
    grid-template-columns: 1fr;
  }

  .calendar-card {
    position: static;
  }
}

@media (max-width: 1024px) {
  .menu-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 640px) {
  .menu-grid {
    grid-template-columns: 1fr;
  }
}
</style>

