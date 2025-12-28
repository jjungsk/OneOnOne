<template>
  <div class="oneonone-container">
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
      <div class="content-wrapper">
        <div class="tabs">
          <button
            v-for="tab in tabs"
            :key="tab.id"
            @click="activeTab = tab.id"
            :class="['tab-button', { active: activeTab === tab.id }]"
          >
            {{ tab.label }}
          </button>
          <button @click="showCreateForm = true" class="create-button">
            + 신청하기
          </button>
        </div>

        <div class="tab-content">
          <!-- 내가 신청한 OneOnOne -->
          <div v-if="activeTab === 'requested'" class="list-container">
            <div v-if="loading" class="loading">로딩 중...</div>
            <div v-else-if="requestedList.length === 0" class="empty-state">
              <p>신청한 OneOnOne이 없습니다.</p>
            </div>
            <div v-else class="oneonone-list">
              <div
                v-for="item in requestedList"
                :key="item.id"
                @click="viewDetail(item.id)"
                class="oneonone-card"
              >
                <div class="card-header">
                  <h3>{{ item.title }}</h3>
                  <span :class="['status-badge', getStatusClass(item.status)]">
                    {{ getStatusText(item.status) }}
                  </span>
                </div>
                <div class="card-body">
                  <p><strong>수신자:</strong> {{ item.receiver.name }}</p>
                  <p v-if="item.scheduledAt">
                    <strong>일정:</strong> {{ formatDateTime(item.scheduledAt) }}
                  </p>
                  <p><strong>신청일:</strong> {{ formatDateTime(item.requestedAt) }}</p>
                </div>
              </div>
            </div>
          </div>

          <!-- 내가 받은 OneOnOne -->
          <div v-if="activeTab === 'received'" class="list-container">
            <div v-if="loading" class="loading">로딩 중...</div>
            <div v-else-if="receivedList.length === 0" class="empty-state">
              <p>받은 OneOnOne이 없습니다.</p>
            </div>
            <div v-else class="oneonone-list">
              <div
                v-for="item in receivedList"
                :key="item.id"
                @click="viewDetail(item.id)"
                class="oneonone-card"
              >
                <div class="card-header">
                  <h3>{{ item.title }}</h3>
                  <span :class="['status-badge', getStatusClass(item.status)]">
                    {{ getStatusText(item.status) }}
                  </span>
                </div>
                <div class="card-body">
                  <p><strong>신청자:</strong> {{ item.requester.name }}</p>
                  <p v-if="item.scheduledAt">
                    <strong>일정:</strong> {{ formatDateTime(item.scheduledAt) }}
                  </p>
                  <p><strong>신청일:</strong> {{ formatDateTime(item.requestedAt) }}</p>
                </div>
                <div v-if="item.status === 'PENDING'" class="card-actions">
                  <button @click.stop="acceptOneOnOne(item.id)" class="action-button accept">
                    수락
                  </button>
                  <button @click.stop="rejectOneOnOne(item.id)" class="action-button reject">
                    거절
                  </button>
                </div>
              </div>
            </div>
          </div>

          <!-- 히스토리 -->
          <div v-if="activeTab === 'history'" class="list-container">
            <div v-if="loading" class="loading">로딩 중...</div>
            <div v-else-if="historyList.length === 0" class="empty-state">
              <p>히스토리가 없습니다.</p>
            </div>
            <div v-else class="oneonone-list">
              <div
                v-for="item in historyList"
                :key="item.id"
                @click="viewDetail(item.id)"
                class="oneonone-card"
              >
                <div class="card-header">
                  <h3>{{ item.title }}</h3>
                  <span :class="['status-badge', getStatusClass(item.status)]">
                    {{ getStatusText(item.status) }}
                  </span>
                </div>
                <div class="card-body">
                  <p>
                    <strong>{{ item.requester.bu === currentUser?.bu && item.requester.emplid === currentUser?.emplid ? '수신자' : '신청자' }}:</strong>
                    {{ item.requester.bu === currentUser?.bu && item.requester.emplid === currentUser?.emplid ? item.receiver.name : item.requester.name }}
                  </p>
                  <p v-if="item.scheduledAt">
                    <strong>일정:</strong> {{ formatDateTime(item.scheduledAt) }}
                  </p>
                  <p><strong>신청일:</strong> {{ formatDateTime(item.requestedAt) }}</p>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </main>

    <!-- 신청 폼 모달 -->
    <OneOnOneForm
      v-if="showCreateForm"
      @close="showCreateForm = false"
      @created="handleCreated"
    />
  </div>
</template>

<script>
import { ref, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import sessionService from '../services/sessionService';
import { oneOnOneApi } from '../api/oneonone';
import OneOnOneForm from './OneOnOneForm.vue';

export default {
  name: 'OneOnOne',
  components: {
    OneOnOneForm,
  },
  setup() {
    const router = useRouter();
    const currentUser = ref(sessionService.getCurrentUser());
    const activeTab = ref('requested');
    const showCreateForm = ref(false);
    const loading = ref(false);
    const requestedList = ref([]);
    const receivedList = ref([]);
    const historyList = ref([]);

    const tabs = [
      { id: 'requested', label: '내가 신청한' },
      { id: 'received', label: '내가 받은' },
      { id: 'history', label: '히스토리' },
    ];

    const loadData = async () => {
      loading.value = true;
      try {
        const [requested, received, history] = await Promise.all([
          oneOnOneApi.getRequested(),
          oneOnOneApi.getReceived(),
          oneOnOneApi.getHistory(),
        ]);

        if (requested.data.success) requestedList.value = requested.data.data;
        if (received.data.success) receivedList.value = received.data.data;
        if (history.data.success) historyList.value = history.data.data;
      } catch (error) {
        console.error('데이터 로드 실패:', error);
      } finally {
        loading.value = false;
      }
    };

    const viewDetail = (id) => {
      // 히스토리 탭에서 클릭한 경우 쿼리 파라미터 추가
      if (activeTab.value === 'history') {
        router.push(`/oneonone/${id}?history=true`);
      } else {
        router.push(`/oneonone/${id}`);
      }
    };

    const acceptOneOnOne = async (id) => {
      try {
        const response = await oneOnOneApi.accept(id);
        if (response.data.success) {
          await loadData();
        }
      } catch (error) {
        console.error('수락 실패:', error);
        alert('수락에 실패했습니다.');
      }
    };

    const rejectOneOnOne = async (id) => {
      if (!confirm('정말 거절하시겠습니까?')) return;
      try {
        const response = await oneOnOneApi.reject(id);
        if (response.data.success) {
          await loadData();
        }
      } catch (error) {
        console.error('거절 실패:', error);
        alert('거절에 실패했습니다.');
      }
    };

    const handleCreated = () => {
      showCreateForm.value = false;
      loadData();
    };

    const getStatusText = (status) => {
      const statusMap = {
        PENDING: '대기중',
        ACCEPTED: '수락됨',
        REJECTED: '거절됨',
        CANCELLED: '취소됨',
      };
      return statusMap[status] || status;
    };

    const getStatusClass = (status) => {
      const classMap = {
        PENDING: 'status-pending',
        ACCEPTED: 'status-accepted',
        REJECTED: 'status-rejected',
        CANCELLED: 'status-cancelled',
      };
      return classMap[status] || '';
    };

    const formatDateTime = (dateTime) => {
      if (!dateTime) return '';
      const date = new Date(dateTime);
      return date.toLocaleString('ko-KR', {
        year: 'numeric',
        month: '2-digit',
        day: '2-digit',
        hour: '2-digit',
        minute: '2-digit',
      });
    };

    const handleLogout = async () => {
      await sessionService.logout();
      router.push('/login');
    };

    const goToHome = () => {
      router.push('/');
    };

    onMounted(async () => {
      const result = await sessionService.checkSession();
      if (!result.success) {
        router.push('/login');
      } else {
        currentUser.value = result.user;
        await loadData();
      }
    });

    return {
      currentUser,
      activeTab,
      showCreateForm,
      loading,
      requestedList,
      receivedList,
      historyList,
      tabs,
      viewDetail,
      acceptOneOnOne,
      rejectOneOnOne,
      handleCreated,
      getStatusText,
      getStatusClass,
      formatDateTime,
      handleLogout,
      goToHome,
    };
  },
};
</script>

<style scoped>
.oneonone-container {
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

.main-content {
  max-width: 1400px;
  margin: 2rem auto;
  padding: 0 2rem;
}

.content-wrapper {
  background: rgba(255, 255, 255, 0.9);
  backdrop-filter: blur(20px);
  border-radius: 24px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.1);
  overflow: hidden;
}

.tabs {
  display: flex;
  gap: 0.5rem;
  padding: 1.5rem;
  border-bottom: 1px solid #e5e7eb;
  align-items: center;
}

.tab-button {
  padding: 0.75rem 1.5rem;
  background: transparent;
  border: none;
  border-radius: 10px;
  cursor: pointer;
  font-size: 1rem;
  font-weight: 500;
  color: #6b7280;
  transition: all 0.3s;
}

.tab-button:hover {
  background: #f3f4f6;
  color: #111827;
}

.tab-button.active {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.3);
}

.create-button {
  margin-left: auto;
  padding: 0.75rem 1.5rem;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border: none;
  border-radius: 10px;
  cursor: pointer;
  font-size: 1rem;
  font-weight: 600;
  transition: all 0.3s;
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.3);
}

.create-button:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(102, 126, 234, 0.4);
}

.tab-content {
  padding: 2rem;
}

.list-container {
  min-height: 400px;
}

.loading,
.empty-state {
  text-align: center;
  padding: 3rem;
  color: #6b7280;
}

.oneonone-list {
  display: grid;
  gap: 1.5rem;
}

.oneonone-card {
  background: white;
  border: 2px solid #e5e7eb;
  border-radius: 16px;
  padding: 1.5rem;
  cursor: pointer;
  transition: all 0.3s;
}

.oneonone-card:hover {
  border-color: #667eea;
  transform: translateY(-2px);
  box-shadow: 0 8px 24px rgba(102, 126, 234, 0.15);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1rem;
}

.card-header h3 {
  margin: 0;
  font-size: 1.25rem;
  font-weight: 600;
  color: #111827;
}

.status-badge {
  padding: 0.375rem 0.75rem;
  border-radius: 8px;
  font-size: 0.875rem;
  font-weight: 600;
}

.status-pending {
  background: #fef3c7;
  color: #92400e;
}

.status-accepted {
  background: #d1fae5;
  color: #065f46;
}

.status-rejected {
  background: #fee2e2;
  color: #991b1b;
}

.status-cancelled {
  background: #e5e7eb;
  color: #374151;
}

.card-body {
  margin-bottom: 1rem;
}

.card-body p {
  margin: 0.5rem 0;
  color: #6b7280;
  font-size: 0.9rem;
}

.card-body strong {
  color: #111827;
}

.card-actions {
  display: flex;
  gap: 0.75rem;
  margin-top: 1rem;
}

.action-button {
  padding: 0.5rem 1rem;
  border: none;
  border-radius: 8px;
  cursor: pointer;
  font-size: 0.875rem;
  font-weight: 600;
  transition: all 0.3s;
}

.action-button.accept {
  background: #10b981;
  color: white;
}

.action-button.accept:hover {
  background: #059669;
}

.action-button.reject {
  background: #ef4444;
  color: white;
}

.action-button.reject:hover {
  background: #dc2626;
}
</style>
