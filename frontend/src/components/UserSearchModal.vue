<template>
  <div v-if="isOpen" class="modal-overlay" @click="closeModal">
    <div class="modal-content" @click.stop>
      <div class="modal-header">
        <h3>임직원 검색</h3>
        <button @click="closeModal" class="close-button">×</button>
      </div>
      <div class="modal-body">
        <div class="search-box">
          <input
            v-model="searchQuery"
            @input="handleSearch"
            type="text"
            placeholder="이름을 입력하세요"
            class="search-input"
          />
        </div>
        <div v-if="loading" class="loading">검색 중...</div>
        <div v-else-if="users.length === 0 && searchQuery" class="no-results">
          검색 결과가 없습니다.
        </div>
        <div v-else class="user-list">
          <div
            v-for="user in users"
            :key="`${user.bu}-${user.emplid}-${user.rcd}`"
            @click="selectUser(user)"
            class="user-item"
          >
            <div class="user-name">{{ user.name }}</div>
            <div class="user-info">
              <span>{{ user.companyName }}</span>
              <span v-if="user.deptName"> · {{ user.deptName }}</span>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { ref, watch } from 'vue';
import { userApi } from '../api/oneonone';

export default {
  name: 'UserSearchModal',
  props: {
    isOpen: {
      type: Boolean,
      default: false,
    },
  },
  emits: ['close', 'select'],
  setup(props, { emit }) {
    const searchQuery = ref('');
    const users = ref([]);
    const loading = ref(false);

    const handleSearch = async () => {
      if (!searchQuery.value.trim()) {
        users.value = [];
        return;
      }

      loading.value = true;
      try {
        const response = await userApi.search(searchQuery.value);
        if (response.data.success) {
          users.value = response.data.users;
        }
      } catch (error) {
        console.error('검색 실패:', error);
        users.value = [];
      } finally {
        loading.value = false;
      }
    };

    const selectUser = (user) => {
      emit('select', user);
      closeModal();
    };

    const closeModal = () => {
      searchQuery.value = '';
      users.value = [];
      emit('close');
    };

    watch(() => props.isOpen, (newVal) => {
      if (!newVal) {
        searchQuery.value = '';
        users.value = [];
      }
    });

    return {
      searchQuery,
      users,
      loading,
      handleSearch,
      selectUser,
      closeModal,
    };
  },
};
</script>

<style scoped>
.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  backdrop-filter: blur(4px);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
}

.modal-content {
  background: white;
  border-radius: 20px;
  width: 90%;
  max-width: 500px;
  max-height: 80vh;
  display: flex;
  flex-direction: column;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
}

.modal-header {
  padding: 1.5rem;
  border-bottom: 1px solid #e5e7eb;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.modal-header h3 {
  margin: 0;
  font-size: 1.25rem;
  font-weight: 600;
  color: #111827;
}

.close-button {
  background: none;
  border: none;
  font-size: 2rem;
  color: #6b7280;
  cursor: pointer;
  line-height: 1;
  padding: 0;
  width: 32px;
  height: 32px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 8px;
  transition: all 0.2s;
}

.close-button:hover {
  background: #f3f4f6;
  color: #111827;
}

.modal-body {
  padding: 1.5rem;
  overflow-y: auto;
  flex: 1;
}

.search-box {
  margin-bottom: 1.5rem;
}

.search-input {
  width: 100%;
  padding: 0.875rem 1rem;
  border: 2px solid #e5e7eb;
  border-radius: 12px;
  font-size: 1rem;
  transition: all 0.3s;
}

.search-input:focus {
  outline: none;
  border-color: #667eea;
  box-shadow: 0 0 0 4px rgba(102, 126, 234, 0.1);
}

.loading,
.no-results {
  text-align: center;
  padding: 2rem;
  color: #6b7280;
}

.user-list {
  display: flex;
  flex-direction: column;
  gap: 0.75rem;
}

.user-item {
  padding: 1rem;
  border: 2px solid #e5e7eb;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s;
}

.user-item:hover {
  border-color: #667eea;
  background: rgba(102, 126, 234, 0.05);
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.15);
}

.user-name {
  font-weight: 600;
  color: #111827;
  margin-bottom: 0.25rem;
  font-size: 1rem;
}

.user-info {
  font-size: 0.875rem;
  color: #6b7280;
}
</style>

