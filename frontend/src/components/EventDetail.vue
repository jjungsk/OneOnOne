<template>
  <div class="modal-overlay" @click="closeModal">
    <div class="modal-content" @click.stop>
      <div class="modal-header">
        <h3>일정 상세</h3>
        <button @click="closeModal" class="close-button">×</button>
      </div>
      <div class="modal-body">
        <div class="event-detail">
          <div class="detail-item">
            <span class="detail-label">제목</span>
            <span class="detail-value">{{ event.title }}</span>
          </div>
          <div class="detail-item">
            <span class="detail-label">종류</span>
            <span :class="['event-type-badge', getEventTypeClass(event.eventType)]">
              {{ getEventTypeText(event.eventType) }}
            </span>
          </div>
          <div class="detail-item">
            <span class="detail-label">시작 시간</span>
            <span class="detail-value">{{ formatDateTime(event.startTime) }}</span>
          </div>
          <div class="detail-item">
            <span class="detail-label">종료 시간</span>
            <span class="detail-value">{{ formatDateTime(event.endTime) }}</span>
          </div>
          <div class="detail-item" v-if="event.description">
            <span class="detail-label">설명</span>
            <span class="detail-value">{{ event.description }}</span>
          </div>
          <div class="detail-item" v-if="event.location">
            <span class="detail-label">장소</span>
            <span class="detail-value">{{ event.location }}</span>
          </div>
        </div>
        <div class="action-buttons">
          <button @click="editEvent" class="edit-button">수정</button>
          <button @click="deleteEvent" class="delete-button">삭제</button>
        </div>
      </div>
    </div>

    <EventForm
      v-if="showEditForm"
      :event="event"
      @close="showEditForm = false"
      @saved="handleUpdated"
    />
  </div>
</template>

<script>
import { ref } from 'vue';
import { calendarApi } from '../api/calendar';
import EventForm from './EventForm.vue';

export default {
  name: 'EventDetail',
  components: {
    EventForm,
  },
  props: {
    event: {
      type: Object,
      required: true,
    },
  },
  emits: ['close', 'updated', 'deleted'],
  setup(props, { emit }) {
    const showEditForm = ref(false);

    const getEventTypeClass = (type) => {
      const classMap = {
        MEETING: 'event-meeting',
        ONE_ON_ONE: 'event-oneonone',
        PERSONAL: 'event-personal',
        OTHER: 'event-other',
      };
      return classMap[type] || 'event-other';
    };

    const getEventTypeText = (type) => {
      const textMap = {
        MEETING: '회의',
        ONE_ON_ONE: '1on1',
        PERSONAL: '개인',
        OTHER: '기타',
      };
      return textMap[type] || '기타';
    };

    const formatDateTime = (dateTime) => {
      const date = new Date(dateTime);
      return date.toLocaleString('ko-KR', {
        year: 'numeric',
        month: '2-digit',
        day: '2-digit',
        hour: '2-digit',
        minute: '2-digit',
      });
    };

    const editEvent = () => {
      showEditForm.value = true;
    };

    const deleteEvent = async () => {
      if (!confirm('정말 삭제하시겠습니까?')) return;
      try {
        const response = await calendarApi.deleteEvent(props.event.id);
        if (response.data.success) {
          emit('deleted');
          closeModal();
        } else {
          alert(response.data.message || '삭제에 실패했습니다.');
        }
      } catch (error) {
        console.error('삭제 실패:', error);
        alert(error.response?.data?.message || '삭제에 실패했습니다.');
      }
    };

    const closeModal = () => {
      emit('close');
    };

    const handleUpdated = () => {
      showEditForm.value = false;
      emit('updated');
      closeModal();
    };

    return {
      showEditForm,
      getEventTypeClass,
      getEventTypeText,
      formatDateTime,
      editEvent,
      deleteEvent,
      closeModal,
      handleUpdated,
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
  max-height: 90vh;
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
}

.event-detail {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
  margin-bottom: 2rem;
}

.detail-item {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.detail-label {
  font-size: 0.875rem;
  color: #6b7280;
  font-weight: 500;
}

.detail-value {
  font-size: 1rem;
  color: #111827;
  font-weight: 600;
}

.event-type-badge {
  display: inline-block;
  padding: 0.375rem 0.75rem;
  border-radius: 8px;
  font-size: 0.875rem;
  font-weight: 600;
}

.event-meeting {
  background: #dbeafe;
  color: #1e40af;
}

.event-oneonone {
  background: #fce7f3;
  color: #9f1239;
}

.event-personal {
  background: #fef3c7;
  color: #92400e;
}

.event-other {
  background: #e5e7eb;
  color: #374151;
}

.action-buttons {
  display: flex;
  gap: 1rem;
}

.edit-button,
.delete-button {
  flex: 1;
  padding: 0.875rem;
  border: none;
  border-radius: 12px;
  font-size: 1rem;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s;
}

.edit-button {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.3);
}

.edit-button:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(102, 126, 234, 0.4);
}

.delete-button {
  background: linear-gradient(135deg, #ef4444 0%, #dc2626 100%);
  color: white;
  box-shadow: 0 4px 12px rgba(239, 68, 68, 0.3);
}

.delete-button:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(239, 68, 68, 0.4);
}
</style>

