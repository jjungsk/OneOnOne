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
      <div v-if="loading" class="loading">로딩 중...</div>
      <div v-else-if="oneOnOne" class="detail-wrapper">
        <div class="detail-header">
          <button @click="goBack" class="back-button">← 뒤로</button>
          <h2>{{ oneOnOne.title }}</h2>
          <span :class="['status-badge', getStatusClass(oneOnOne.status)]">
            {{ getStatusText(oneOnOne.status) }}
          </span>
        </div>

        <div class="detail-content">
          <div class="info-section">
            <div class="section-header">
              <h3>기본 정보</h3>
              <!-- 히스토리 모드가 아닐 때만 수정/삭제 버튼 표시 -->
              <div v-if="!isHistoryMode && isRequester" class="action-buttons">
                <button @click="showEditForm = true" class="edit-button">수정</button>
                <button @click="handleDelete" class="delete-button">삭제</button>
              </div>
            </div>
            <div class="info-grid">
              <div class="info-item">
                <span class="info-label">신청자</span>
                <span class="info-value">{{ oneOnOne.requester.name }}</span>
              </div>
              <div class="info-item">
                <span class="info-label">수신자</span>
                <span class="info-value">{{ oneOnOne.receiver.name }}</span>
              </div>
              <div class="info-item" v-if="oneOnOne.scheduledAt">
                <span class="info-label">일정</span>
                <span class="info-value">{{ formatDateTime(oneOnOne.scheduledAt) }}</span>
              </div>
              <div class="info-item">
                <span class="info-label">신청일</span>
                <span class="info-value">{{ formatDateTime(oneOnOne.requestedAt) }}</span>
              </div>
            </div>
          </div>

          <!-- 히스토리 모드에서만 노트 표시 -->
          <div v-if="isHistoryMode" class="notes-section">
            <div class="section-header">
              <h3>노트</h3>
              <!-- 히스토리 모드에서는 항상 노트 추가 버튼 표시 -->
              <button @click="showNoteForm = true" class="add-note-button">+ 노트 추가</button>
            </div>
            <div v-if="notes.length === 0" class="empty-notes">
              작성된 노트가 없습니다.
            </div>
            <div v-else class="notes-list">
              <div
                v-for="note in notes"
                :key="note.id"
                class="note-card"
                :class="{ 
                  'note-shared': note.isShared, 
                  'note-not-shared': !note.isShared,
                  'note-mine': isMyNote(note),
                  'note-other': !isMyNote(note)
                }"
              >
                <div class="note-header">
                  <div class="note-author-info">
                    <strong class="note-author-name">{{ note.author.name }}</strong>
                    <span class="note-date">{{ formatDateTime(note.createdAt) }}</span>
                    <span v-if="isMyNote(note)" class="note-badge-mine">내 노트</span>
                  </div>
                  <div class="note-actions" v-if="isMyNote(note)">
                    <button @click="editNote(note)" class="icon-button" title="수정">✏️</button>
                    <button @click="deleteNote(note.id)" class="icon-button" title="삭제">🗑️</button>
                  </div>
                </div>
                <div class="note-content">
                  <h4>{{ note.title }}</h4>
                  <!-- 히스토리 모드: 공유된 노트만 내용 표시, 일반 모드: 모든 내용 표시 -->
                  <p v-if="!isHistoryMode || note.isShared || isMyNote(note)">{{ note.content }}</p>
                  <p v-else class="note-content-hidden">공유되지 않은 노트입니다.</p>
                </div>
                <div class="note-footer" v-if="isMyNote(note)">
                  <label class="share-toggle">
                    <input
                      type="checkbox"
                      :checked="note.isShared"
                      @change="toggleShare(note)"
                      :disabled="!isMyNote(note)"
                    />
                    <span>상대방에게 공유</span>
                  </label>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </main>

    <!-- 노트 작성/수정 모달 -->
    <NoteForm
      v-if="showNoteForm"
      :one-on-one-id="oneOnOneId"
      :note="editingNote"
      @close="closeNoteForm"
      @saved="loadNotes"
    />

    <!-- OneOnOne 수정 모달 -->
    <OneOnOneEditForm
      v-if="showEditForm"
      :one-on-one="oneOnOne"
      @close="showEditForm = false"
      @updated="handleUpdated"
    />
  </div>
</template>

<script>
import { ref, computed, onMounted } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import sessionService from '../services/sessionService';
import { oneOnOneApi } from '../api/oneonone';
import NoteForm from './NoteForm.vue';
import OneOnOneEditForm from './OneOnOneEditForm.vue';

export default {
  name: 'OneOnOneDetail',
  components: {
    NoteForm,
    OneOnOneEditForm,
  },
  setup() {
    const route = useRoute();
    const router = useRouter();
    const oneOnOneId = ref(route.params.id);
    const currentUser = ref(sessionService.getCurrentUser());
    const loading = ref(false);
    const oneOnOne = ref(null);
    const notes = ref([]);
    const showNoteForm = ref(false);
    const editingNote = ref(null);
    const showEditForm = ref(false);

    // 히스토리 모드 확인
    const isHistoryMode = computed(() => {
      return route.query.history === 'true';
    });

    const isRequester = computed(() => {
      if (!oneOnOne.value || !currentUser.value) return false;
      return oneOnOne.value.requester.bu === currentUser.value.bu &&
             oneOnOne.value.requester.emplid === currentUser.value.emplid &&
             oneOnOne.value.requester.rcd === currentUser.value.rcd;
    });

    const loadData = async () => {
      loading.value = true;
      try {
        const [oneOnOneRes, notesRes] = await Promise.all([
          oneOnOneApi.getOne(oneOnOneId.value),
          oneOnOneApi.getNotes(oneOnOneId.value),
        ]);

        if (oneOnOneRes.data.success) {
          oneOnOne.value = oneOnOneRes.data.data;
        }
        if (notesRes.data.success) {
          // 작성 시간순 정렬
          notes.value = notesRes.data.data.sort((a, b) => {
            return new Date(a.createdAt) - new Date(b.createdAt);
          });
        }
      } catch (error) {
        console.error('데이터 로드 실패:', error);
      } finally {
        loading.value = false;
      }
    };

    const loadNotes = async () => {
      try {
        const response = await oneOnOneApi.getNotes(oneOnOneId.value);
        if (response.data.success) {
          // 작성 시간순 정렬
          notes.value = response.data.data.sort((a, b) => {
            return new Date(a.createdAt) - new Date(b.createdAt);
          });
        }
      } catch (error) {
        console.error('노트 로드 실패:', error);
      }
    };

    const isMyNote = (note) => {
      return note.author.bu === currentUser.value?.bu &&
             note.author.emplid === currentUser.value?.emplid &&
             note.author.rcd === currentUser.value?.rcd;
    };

    const editNote = (note) => {
      editingNote.value = note;
      showNoteForm.value = true;
    };

    const deleteNote = async (noteId) => {
      if (!confirm('정말 삭제하시겠습니까?')) return;
      try {
        const response = await oneOnOneApi.deleteNote(oneOnOneId.value, noteId);
        if (response.data.success) {
          await loadNotes();
        }
      } catch (error) {
        console.error('삭제 실패:', error);
        alert('삭제에 실패했습니다.');
      }
    };

    const toggleShare = async (note) => {
      if (!isMyNote(note)) return;
      try {
        const response = await oneOnOneApi.updateNote(oneOnOneId.value, note.id, {
          title: note.title,
          content: note.content,
          isShared: !note.isShared,
        });
        if (response.data.success) {
          await loadNotes();
        }
      } catch (error) {
        console.error('공유 상태 변경 실패:', error);
        alert('공유 상태 변경에 실패했습니다.');
      }
    };

    const closeNoteForm = () => {
      showNoteForm.value = false;
      editingNote.value = null;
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

    const goBack = () => {
      router.push('/oneonone');
    };

    const goToHome = () => {
      router.push('/');
    };

    const handleLogout = async () => {
      await sessionService.logout();
      router.push('/login');
    };

    const handleDelete = async () => {
      if (!confirm('정말 삭제하시겠습니까?')) return;
      try {
        const response = await oneOnOneApi.delete(oneOnOneId.value);
        if (response.data.success) {
          alert('삭제되었습니다.');
          router.push('/oneonone');
        } else {
          alert(response.data.message || '삭제에 실패했습니다.');
        }
      } catch (error) {
        console.error('삭제 실패:', error);
        alert(error.response?.data?.message || '삭제에 실패했습니다.');
      }
    };

    const handleUpdated = async () => {
      showEditForm.value = false;
      await loadData();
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
      oneOnOneId,
      currentUser,
      loading,
      oneOnOne,
      notes,
      showNoteForm,
      editingNote,
      showEditForm,
      isRequester,
      isHistoryMode,
      loadNotes,
      isMyNote,
      editNote,
      deleteNote,
      toggleShare,
      closeNoteForm,
      handleDelete,
      handleUpdated,
      getStatusText,
      getStatusClass,
      formatDateTime,
      goBack,
      goToHome,
      handleLogout,
    };
  },
};
</script>

<style scoped>
/* OneOnOneDetail 스타일은 OneOnOne.vue와 유사하므로 생략하고 필요한 부분만 추가 */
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

.loading {
  text-align: center;
  padding: 3rem;
  color: #6b7280;
}

.detail-wrapper {
  background: rgba(255, 255, 255, 0.9);
  backdrop-filter: blur(20px);
  border-radius: 24px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.1);
  padding: 2rem;
}

.detail-header {
  display: flex;
  align-items: center;
  gap: 1rem;
  margin-bottom: 2rem;
  padding-bottom: 1.5rem;
  border-bottom: 1px solid #e5e7eb;
}

.back-button {
  background: #f3f4f6;
  border: none;
  padding: 0.5rem 1rem;
  border-radius: 8px;
  cursor: pointer;
  font-size: 1rem;
  color: #374151;
  transition: all 0.3s;
}

.back-button:hover {
  background: #e5e7eb;
}

.detail-header h2 {
  flex: 1;
  margin: 0;
  font-size: 1.75rem;
  font-weight: 700;
  color: #111827;
}

.status-badge {
  padding: 0.5rem 1rem;
  border-radius: 10px;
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

.detail-content {
  display: flex;
  flex-direction: column;
  gap: 2rem;
}

.info-section,
.notes-section {
  background: white;
  border: 2px solid #e5e7eb;
  border-radius: 16px;
  padding: 1.5rem;
}

.info-section h3,
.notes-section h3 {
  margin: 0;
  font-size: 1.25rem;
  font-weight: 600;
  color: #111827;
}

.action-buttons {
  display: flex;
  gap: 0.75rem;
}

.edit-button,
.delete-button {
  padding: 0.5rem 1rem;
  border: none;
  border-radius: 8px;
  cursor: pointer;
  font-size: 0.875rem;
  font-weight: 600;
  transition: all 0.3s;
}

.edit-button {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  box-shadow: 0 2px 8px rgba(102, 126, 234, 0.3);
}

.edit-button:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.4);
}

.delete-button {
  background: linear-gradient(135deg, #ef4444 0%, #dc2626 100%);
  color: white;
  box-shadow: 0 2px 8px rgba(239, 68, 68, 0.3);
}

.delete-button:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(239, 68, 68, 0.4);
}

.info-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 1.5rem;
}

.info-item {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.info-label {
  font-size: 0.875rem;
  color: #6b7280;
  font-weight: 500;
}

.info-value {
  font-size: 1rem;
  color: #111827;
  font-weight: 600;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1.5rem;
}

.add-note-button {
  padding: 0.5rem 1rem;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border: none;
  border-radius: 8px;
  cursor: pointer;
  font-size: 0.875rem;
  font-weight: 600;
  transition: all 0.3s;
}

.add-note-button:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.3);
}

.empty-notes {
  text-align: center;
  padding: 2rem;
  color: #6b7280;
}

.notes-list {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.note-card {
  background: #f9fafb;
  border: 2px solid #e5e7eb;
  border-radius: 12px;
  padding: 1.25rem;
}

.note-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1rem;
}

.note-header strong {
  color: #111827;
  margin-right: 0.5rem;
}

.note-date {
  font-size: 0.875rem;
  color: #6b7280;
}

.note-actions {
  display: flex;
  gap: 0.5rem;
}

.icon-button {
  background: none;
  border: none;
  cursor: pointer;
  font-size: 1.25rem;
  padding: 0.25rem;
  transition: transform 0.2s;
}

.icon-button:hover {
  transform: scale(1.2);
}

.note-content h4 {
  margin: 0 0 0.5rem 0;
  font-size: 1.125rem;
  color: #111827;
}

.note-content p {
  margin: 0;
  color: #374151;
  line-height: 1.6;
}

.note-footer {
  margin-top: 1rem;
  padding-top: 1rem;
  border-top: 1px solid #e5e7eb;
}

.share-toggle {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  cursor: pointer;
  font-size: 0.875rem;
  color: #6b7280;
}

.share-toggle input[type="checkbox"]:disabled {
  cursor: not-allowed;
}

.note-shared {
  border-color: #667eea;
  background: rgba(102, 126, 234, 0.05);
}

.note-not-shared {
  border-color: #d1d5db;
  background: #f9fafb;
}

.note-content-hidden {
  margin: 0;
  color: #9ca3af;
  font-style: italic;
}

.note-author-info {
  display: flex;
  align-items: center;
  gap: 0.75rem;
  flex-wrap: wrap;
}

.note-author-name {
  color: #111827;
  font-size: 1rem;
}

.note-badge-mine {
  padding: 0.25rem 0.5rem;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border-radius: 6px;
  font-size: 0.75rem;
  font-weight: 600;
}

.note-mine {
  border-left: 4px solid #667eea;
}

.note-other {
  border-left: 4px solid #d1d5db;
}
</style>

