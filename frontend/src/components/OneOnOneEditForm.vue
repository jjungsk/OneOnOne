<template>
  <div class="modal-overlay" @click="closeModal">
    <div class="modal-content" @click.stop>
      <div class="modal-header">
        <h3>OneOnOne 수정</h3>
        <button @click="closeModal" class="close-button">×</button>
      </div>
      <div class="modal-body">
        <form @submit.prevent="handleSubmit">
          <div class="form-group">
            <label>제목</label>
            <input
              v-model="form.title"
              type="text"
              placeholder="제목을 입력하세요"
              class="form-input"
            />
          </div>

          <div v-if="receiverUser" class="form-group">
            <label>시간 길이</label>
            <div class="duration-options">
              <button
                v-for="duration in durationOptions"
                :key="duration.value"
                type="button"
                @click="form.durationMinutes = duration.value"
                :class="['duration-button', { active: form.durationMinutes === duration.value }]"
              >
                {{ duration.label }}
              </button>
            </div>
          </div>

          <div v-if="receiverUser" class="form-group">
            <ReceiverCalendar
              :selected-user="receiverUser"
              :duration-minutes="form.durationMinutes"
              @time-selected="handleTimeSelected"
            />
          </div>

          <div v-if="selectedTimeSlot" class="form-group">
            <label>선택된 일정</label>
            <div class="selected-time-display">
              {{ formatSelectedTime() }}
            </div>
          </div>

          <div class="form-actions">
            <button type="button" @click="closeModal" class="cancel-button">취소</button>
            <button type="submit" :disabled="submitting" class="submit-button">
              {{ submitting ? '수정 중...' : '수정하기' }}
            </button>
          </div>
        </form>
      </div>
    </div>
  </div>
</template>

<script>
import { ref, computed, onMounted } from 'vue';
import { oneOnOneApi } from '../api/oneonone';
import ReceiverCalendar from './ReceiverCalendar.vue';

export default {
  name: 'OneOnOneEditForm',
  components: {
    ReceiverCalendar,
  },
  props: {
    oneOnOne: {
      type: Object,
      required: true,
    },
  },
  emits: ['close', 'updated'],
  setup(props, { emit }) {
    const submitting = ref(false);
    const selectedTimeSlot = ref(null);
    const form = ref({
      title: '',
      scheduledAt: '',
      durationMinutes: 30,
    });

    const durationOptions = [
      { value: 30, label: '30분' },
      { value: 60, label: '60분' },
      { value: 90, label: '90분' },
      { value: 120, label: '120분' },
    ];

    const receiverUser = computed(() => {
      if (!props.oneOnOne || !props.oneOnOne.receiver) return null;
      return {
        bu: props.oneOnOne.receiver.bu,
        emplid: props.oneOnOne.receiver.emplid,
        rcd: props.oneOnOne.receiver.rcd,
        name: props.oneOnOne.receiver.name,
        emailId: props.oneOnOne.receiver.emailId || '', // emailId가 없을 수 있으므로 기본값
        companyName: props.oneOnOne.receiver.companyName || '',
        deptName: props.oneOnOne.receiver.deptName || '',
      };
    });

    onMounted(() => {
      if (props.oneOnOne) {
        form.value = {
          title: props.oneOnOne.title || '',
          scheduledAt: props.oneOnOne.scheduledAt 
            ? new Date(props.oneOnOne.scheduledAt).toISOString().slice(0, 16)
            : '',
          durationMinutes: props.oneOnOne.durationMinutes || 30,
        };
        if (props.oneOnOne.scheduledAt) {
          // LocalDateTime을 로컬 시간 ISO 형식으로 변환
          const date = new Date(props.oneOnOne.scheduledAt);
          const year = date.getFullYear();
          const month = String(date.getMonth() + 1).padStart(2, '0');
          const day = String(date.getDate()).padStart(2, '0');
          const hours = String(date.getHours()).padStart(2, '0');
          const minutes = String(date.getMinutes()).padStart(2, '0');
          const seconds = String(date.getSeconds()).padStart(2, '0');
          selectedTimeSlot.value = `${year}-${month}-${day}T${hours}:${minutes}:${seconds}`;
        }
      }
    });

    const handleTimeSelected = (startTime) => {
      // startTime은 로컬 시간 ISO 형식 문자열 (YYYY-MM-DDTHH:mm:ss)
      // 백엔드의 LocalDateTime과 호환되도록 그대로 사용
      selectedTimeSlot.value = startTime;
      form.value.scheduledAt = startTime;
    };

    const formatSelectedTime = () => {
      if (!selectedTimeSlot.value) return '';
      // selectedTimeSlot.value는 로컬 시간 ISO 형식 (YYYY-MM-DDTHH:mm:ss)
      // Date 객체로 변환 (로컬 시간으로 해석)
      const date = new Date(selectedTimeSlot.value);
      if (isNaN(date.getTime())) return '';
      return date.toLocaleString('ko-KR', {
        year: 'numeric',
        month: '2-digit',
        day: '2-digit',
        hour: '2-digit',
        minute: '2-digit',
      });
    };

    const handleSubmit = async () => {
      submitting.value = true;
      try {
        const data = {
          title: form.value.title || null,
          scheduledAt: selectedTimeSlot.value || null,
          durationMinutes: form.value.durationMinutes || 30,
        };

        const response = await oneOnOneApi.update(props.oneOnOne.id, data);
        if (response.data.success) {
          emit('updated');
          closeModal();
        } else {
          alert(response.data.message || '수정에 실패했습니다.');
        }
      } catch (error) {
        console.error('수정 실패:', error);
        alert(error.response?.data?.message || '수정에 실패했습니다.');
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
      receiverUser,
      selectedTimeSlot,
      durationOptions,
      handleTimeSelected,
      formatSelectedTime,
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

.form-input {
  width: 100%;
  padding: 0.875rem 1rem;
  border: 2px solid #e5e7eb;
  border-radius: 12px;
  font-size: 1rem;
  transition: all 0.3s;
  box-sizing: border-box;
}

.form-input:focus {
  outline: none;
  border-color: #667eea;
  box-shadow: 0 0 0 4px rgba(102, 126, 234, 0.1);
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

.selected-time-display {
  padding: 0.875rem 1rem;
  background: rgba(102, 126, 234, 0.1);
  border: 2px solid #667eea;
  border-radius: 12px;
  color: #667eea;
  font-weight: 600;
  text-align: center;
}

.duration-options {
  display: flex;
  gap: 0.75rem;
  flex-wrap: wrap;
}

.duration-button {
  flex: 1;
  min-width: 80px;
  padding: 0.75rem 1rem;
  border: 2px solid #e5e7eb;
  border-radius: 12px;
  background: white;
  color: #374151;
  font-size: 0.875rem;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s;
}

.duration-button:hover {
  border-color: #667eea;
  background: rgba(102, 126, 234, 0.05);
}

.duration-button.active {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border-color: #667eea;
  box-shadow: 0 2px 8px rgba(102, 126, 234, 0.3);
}
</style>

