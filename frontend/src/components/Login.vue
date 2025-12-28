<template>
  <div class="login-container">
    <div class="login-box">
      <h1>PMDS+ OneOnOne</h1>
      <form @submit.prevent="handleLogin">
        <div class="form-group">
          <label for="emailId">로그인 ID</label>
          <input
            id="emailId"
            v-model="emailId"
            type="text"
            placeholder="test1, test2, test3..."
            required
            autofocus
          />
        </div>
        <button type="submit" :disabled="loading" class="login-button">
          {{ loading ? '로그인 중...' : '로그인' }}
        </button>
        <div v-if="error" class="error-message">{{ error }}</div>
      </form>
      <div class="test-users">
        <p>테스트 계정:</p>
        <ul>
          <li>test1 ~ test8</li>
        </ul>
      </div>
    </div>
  </div>
</template>

<script>
import { ref } from 'vue';
import { useRouter } from 'vue-router';
import sessionService from '../services/sessionService';

export default {
  name: 'Login',
  setup() {
    const router = useRouter();
    const emailId = ref('');
    const loading = ref(false);
    const error = ref('');

    const handleLogin = async () => {
      if (!emailId.value.trim()) {
        error.value = '로그인 ID를 입력해주세요.';
        return;
      }

      loading.value = true;
      error.value = '';

      const result = await sessionService.login(emailId.value.trim());

      if (result.success) {
        router.push('/');
      } else {
        error.value = result.message || '로그인에 실패했습니다.';
      }

      loading.value = false;
    };

    return {
      emailId,
      loading,
      error,
      handleLogin,
    };
  },
};
</script>

<style scoped>
.login-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 50%, #667eea 100%);
  background-size: 200% 200%;
  animation: gradientShift 15s ease infinite;
  position: relative;
  overflow: hidden;
}

.login-container::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: radial-gradient(circle at 20% 50%, rgba(120, 119, 198, 0.3), transparent 50%),
              radial-gradient(circle at 80% 80%, rgba(118, 75, 162, 0.3), transparent 50%);
  pointer-events: none;
}

@keyframes gradientShift {
  0% { background-position: 0% 50%; }
  50% { background-position: 100% 50%; }
  100% { background-position: 0% 50%; }
}

.login-box {
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(20px);
  padding: 3rem 3.5rem;
  border-radius: 24px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3),
              0 0 0 1px rgba(255, 255, 255, 0.1);
  width: 100%;
  max-width: 440px;
  position: relative;
  z-index: 1;
  transition: transform 0.3s ease, box-shadow 0.3s ease;
}

.login-box:hover {
  transform: translateY(-2px);
  box-shadow: 0 25px 70px rgba(0, 0, 0, 0.35),
              0 0 0 1px rgba(255, 255, 255, 0.15);
}

.login-box h1 {
  margin: 0 0 0.5rem 0;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  font-size: 2rem;
  font-weight: 700;
  letter-spacing: -0.5px;
}

.login-box h2 {
  margin: 0 0 2.5rem 0;
  color: #6b7280;
  font-size: 1rem;
  font-weight: 400;
  letter-spacing: 0.3px;
}

.form-group {
  margin-bottom: 1.75rem;
}

.form-group label {
  display: block;
  margin-bottom: 0.75rem;
  color: #374151;
  font-weight: 600;
  font-size: 0.9rem;
  letter-spacing: 0.2px;
}

.form-group input {
  width: 100%;
  padding: 1rem 1.25rem;
  border: 2px solid #e5e7eb;
  border-radius: 12px;
  font-size: 1rem;
  box-sizing: border-box;
  transition: all 0.3s ease;
  background: #ffffff;
  color: #111827;
}

.form-group input:focus {
  outline: none;
  border-color: #667eea;
  box-shadow: 0 0 0 4px rgba(102, 126, 234, 0.1);
  transform: translateY(-1px);
}

.form-group input::placeholder {
  color: #9ca3af;
}

.login-button {
  width: 100%;
  padding: 1rem;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border: none;
  border-radius: 12px;
  font-size: 1rem;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 4px 14px rgba(102, 126, 234, 0.4);
  letter-spacing: 0.3px;
}

.login-button:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(102, 126, 234, 0.5);
}

.login-button:active:not(:disabled) {
  transform: translateY(0);
}

.login-button:disabled {
  background: #d1d5db;
  cursor: not-allowed;
  box-shadow: none;
  transform: none;
}

.error-message {
  margin-top: 1.25rem;
  padding: 0.875rem 1rem;
  background: rgba(239, 68, 68, 0.1);
  color: #dc2626;
  border-radius: 10px;
  text-align: center;
  font-size: 0.9rem;
  border: 1px solid rgba(239, 68, 68, 0.2);
}

.test-users {
  margin-top: 2.5rem;
  padding-top: 2rem;
  border-top: 1px solid rgba(229, 231, 235, 0.8);
  font-size: 0.85rem;
  color: #6b7280;
}

.test-users p {
  margin: 0 0 0.75rem 0;
  font-weight: 600;
  color: #374151;
}

.test-users ul {
  margin: 0;
  padding-left: 1.5rem;
  color: #9ca3af;
}
</style>

