<template>
  <div class="modal-overlay" @click="closeModal">
    <div class="modal-content" @click.stop>
      <div class="modal-header">
        <h3>{{ event ? '일정 수정' : '일정 추가' }}</h3>
        <button @click="closeModal" class="close-button">×</button>
      </div>
      <div class="modal-body">
        <form @submit.prevent="handleSubmit">
          <div class="form-group">
            <label>제목</label>
            <input
              v-model="form.title"
              type="text"
              placeholder="일정 제목을 입력하세요"
              class="form-input"
              required
            />
          </div>

          <div class="form-group">
            <label>일정 종류</label>
            <select v-model="form.eventType" class="form-input" required>
              <option value="MEETING">회의</option>
              <option value="ONE_ON_ONE">1on1</option>
              <option value="PERSONAL">개인 일정</option>
              <option value="OTHER">기타</option>
            </select>
          </div>

          <div class="form-group">
            <label>시작 시간</label>
            <input
              v-model="form.startTime"
              type="datetime-local"
              class="form-input"
              required
            />
          </div>

          <div class="form-group">
            <label>종료 시간</label>
            <input
              v-model="form.endTime"
              type="datetime-local"
              class="form-input"
              required
            />
          </div>

          <div class="form-group">
            <label>설명 (선택사항)</label>
            <textarea
              v-model="form.description"
              placeholder="일정 설명을 입력하세요"
              class="form-textarea"
              rows="3"
            ></textarea>
          </div>

          <div class="form-group">
            <label>장소 (선택사항)</label>
            <input
              v-model="form.location"
              type="text"
              placeholder="장소를 입력하세요"
              class="form-input"
            />
          </div>

          <div class="form-actions">
            <button type="button" @click="closeModal" class="cancel-button">취소</button>
            <button type="submit" :disabled="submitting" class="submit-button">
              {{ submitting ? '저장 중...' : (event ? '수정' : '추가') }}
            </button>
          </div>
        </form>
      </div>
    </div>
  </div>
</template>

<script>
import { ref, onMounted } from 'vue';
import { calendarApi } from '../api/calendar';

export default {
  name: 'EventForm',
  props: {
    event: {
      type: Object,
      default: null,
    },
    selectedDate: {
      type: Date,
      default: null,
    },
  },
  emits: ['close', 'saved'],
  setup(props, { emit }) {
    const submitting = ref(false);
    const form = ref({
      title: '',
      eventType: 'MEETING',
      startTime: '',
      endTime: '',
      description: '',
      location: '',
    });

    onMounted(() => {
      if (props.event) {
        // 수정 모드
        form.value = {
          title: props.event.title || '',
          eventType: props.event.eventType || 'MEETING',
          startTime: formatDateTimeLocal(props.event.startTime),
          endTime: formatDateTimeLocal(props.event.endTime),
          description: props.event.description || '',
          location: props.event.location || '',
        };
      } else if (props.selectedDate) {
        // 새 일정 추가 (선택된 날짜로 기본값 설정)
        const date = props.selectedDate;
        const startTime = new Date(date);
        startTime.setHours(9, 0, 0, 0);
        const endTime = new Date(startTime);
        endTime.setHours(10, 0, 0, 0);

        form.value.startTime = formatDateTimeLocal(startTime);
        form.value.endTime = formatDateTimeLocal(endTime);
      }
    });

    const formatDateTimeLocal = (dateTime) => {
      if (!dateTime) return '';
      const date = new Date(dateTime);
      const year = date.getFullYear();
      const month = String(date.getMonth() + 1).padStart(2, '0');
      const day = String(date.getDate()).padStart(2, '0');
      const hours = String(date.getHours()).padStart(2, '0');
      const minutes = String(date.getMinutes()).padStart(2, '0');
      return `${year}-${month}-${day}T${hours}:${minutes}`;
    };

    const handleSubmit = async () => {
      submitting.value = true;
      try {
        const data = {
          title: form.value.title,
          eventType: form.value.eventType,
          startTime: new Date(form.value.startTime).toISOString(),
          endTime: new Date(form.value.endTime).toISOString(),
          description: form.value.description || null,
          location: form.value.location || null,
        };

        if (props.event) {
          const response = await calendarApi.updateEvent(props.event.id, data);
          if (response.data.success) {
            emit('saved');
            closeModal();
          } else {
            alert(response.data.message || '수정에 실패했습니다.');
          }
        } else {
          const response = await calendarApi.createEvent(data);
          if (response.data.success) {
            emit('saved');
            closeModal();
          } else {
            alert(response.data.message || '추가에 실패했습니다.');
          }
        }
      } catch (error) {
        console.error('저장 실패:', error);
        alert(error.response?.data?.message || '저장에 실패했습니다.');
      } finally {
        submitting.value = false;
      }
    };

    const closeModal = () => {
      emit('close');
    };

    return {
      submitting,
      form,
      handleSubmit,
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
  max-width: 600px;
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

.form-group {
  margin-bottom: 1.5rem;
}

.form-group label {
  display: block;
  margin-bottom: 0.5rem;
  font-weight: 600;
  color: #111827;
}

.form-input,
.form-textarea,
select.form-input {
  width: 100%;
  padding: 0.875rem 1rem;
  border: 2px solid #e5e7eb;
  border-radius: 12px;
  font-size: 1rem;
  transition: all 0.3s;
  box-sizing: border-box;
  font-family: inherit;
}

.form-input:focus,
.form-textarea:focus,
select.form-input:focus {
  outline: none;
  border-color: #667eea;
  box-shadow: 0 0 0 4px rgba(102, 126, 234, 0.1);
}

.form-textarea {
  resize: vertical;
}

.form-actions {
  display: flex;
  gap: 1rem;
  margin-top: 2rem;
}

.cancel-button,
.submit-button {
  flex: 1;
  padding: 0.875rem;
  border: none;
  border-radius: 12px;
  font-size: 1rem;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s;
}

.cancel-button {
  background: #f3f4f6;
  color: #374151;
}

.cancel-button:hover {
  background: #e5e7eb;
}

.submit-button {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.3);
}

.submit-button:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(102, 126, 234, 0.4);
}

.submit-button:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}
</style>

