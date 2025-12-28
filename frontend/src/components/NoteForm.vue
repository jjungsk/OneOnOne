<template>
  <div class="modal-overlay" @click="closeModal">
    <div class="modal-content" @click.stop>
      <div class="modal-header">
        <h3>{{ note ? '노트 수정' : '노트 작성' }}</h3>
        <button @click="closeModal" class="close-button">×</button>
      </div>
      <div class="modal-body">
        <form @submit.prevent="handleSubmit">
          <div class="form-group">
            <label>제목</label>
            <input
              v-model="form.title"
              type="text"
              placeholder="노트 제목을 입력하세요"
              class="form-input"
              required
            />
          </div>

          <div class="form-group">
            <label>내용</label>
            <textarea
              v-model="form.content"
              placeholder="노트 내용을 입력하세요"
              class="form-textarea"
              rows="6"
              required
            ></textarea>
          </div>

          <div class="form-group">
            <label class="checkbox-label">
              <input
                v-model="form.isShared"
                type="checkbox"
              />
              <span>상대방에게 공유</span>
            </label>
          </div>

          <div class="form-actions">
            <button type="button" @click="closeModal" class="cancel-button">취소</button>
            <button type="submit" :disabled="submitting" class="submit-button">
              {{ submitting ? '저장 중...' : (note ? '수정' : '작성') }}
            </button>
          </div>
        </form>
      </div>
    </div>
  </div>
</template>

<script>
import { ref, onMounted } from 'vue';
import { oneOnOneApi } from '../api/oneonone';

export default {
  name: 'NoteForm',
  props: {
    oneOnOneId: {
      type: [String, Number],
      required: true,
    },
    note: {
      type: Object,
      default: null,
    },
  },
  emits: ['close', 'saved'],
  setup(props, { emit }) {
    const submitting = ref(false);
    const form = ref({
      title: '',
      content: '',
      isShared: false,
    });

    onMounted(() => {
      if (props.note) {
        form.value = {
          title: props.note.title || '',
          content: props.note.content || '',
          isShared: props.note.isShared || false,
        };
      }
    });

    const handleSubmit = async () => {
      submitting.value = true;
      try {
        if (props.note) {
          const response = await oneOnOneApi.updateNote(props.oneOnOneId, props.note.id, form.value);
          if (response.data.success) {
            emit('saved');
            closeModal();
          } else {
            alert(response.data.message || '수정에 실패했습니다.');
          }
        } else {
          const response = await oneOnOneApi.createNote(props.oneOnOneId, form.value);
          if (response.data.success) {
            emit('saved');
            closeModal();
          } else {
            alert(response.data.message || '작성에 실패했습니다.');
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
      form.value = { title: '', content: '', isShared: false };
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
.form-textarea {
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
.form-textarea:focus {
  outline: none;
  border-color: #667eea;
  box-shadow: 0 0 0 4px rgba(102, 126, 234, 0.1);
}

.form-textarea {
  resize: vertical;
}

.checkbox-label {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  cursor: pointer;
}

.checkbox-label input[type="checkbox"] {
  width: 18px;
  height: 18px;
  cursor: pointer;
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

