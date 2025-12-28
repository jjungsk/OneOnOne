<template>
  <div class="receiver-calendar">
    <h4>{{ selectedUser?.name }}님의 캘린더</h4>
    <div class="calendar-mini">
      <div class="calendar-header-mini">
        <button @click="previousMonth" class="nav-button-mini">←</button>
        <span class="month-year">{{ currentMonthYear }}</span>
        <button @click="nextMonth" class="nav-button-mini">→</button>
      </div>
      <div class="calendar-grid-mini">
        <div class="weekdays-mini">
          <div v-for="day in weekdays" :key="day" class="weekday-mini">{{ day }}</div>
        </div>
        <div class="days-mini">
          <div
            v-for="(day, index) in calendarDays"
            :key="index"
            :class="['day-mini', { 'other-month': !day.isCurrentMonth, 'selected': day.isSelected, 'has-events': day.hasEvents }]"
            @click="selectDate(day.date)"
          >
            <span class="day-number-mini">{{ day.day }}</span>
          </div>
        </div>
      </div>
    </div>

    <div v-if="selectedDate" class="time-slots">
      <h5>{{ formatSelectedDate() }} 가능한 시간대</h5>
      <div v-if="loadingSlots" class="loading">로딩 중...</div>
      <div v-else-if="availableSlots.length === 0" class="no-slots">가능한 시간대가 없습니다.</div>
      <div v-else class="slots-grid">
        <button
          v-for="(slot, index) in availableSlots"
          :key="index"
          @click="selectTimeSlot(slot)"
          :class="['time-slot-button', { 'available': slot.available, 'selected': isSelectedSlot(slot) }]"
          :disabled="!slot.available"
        >
          {{ formatTime(slot.startTime) }}
        </button>
      </div>
    </div>
  </div>
</template>

<script>
import { ref, computed, watch } from 'vue';
import { calendarApi } from '../api/calendar';

export default {
  name: 'ReceiverCalendar',
  props: {
    selectedUser: {
      type: Object,
      default: null,
    },
    durationMinutes: {
      type: Number,
      default: 30,
    },
  },
  emits: ['time-selected'],
  setup(props, { emit }) {
    const currentDate = ref(new Date());
    const selectedDate = ref(null);
    const selectedSlot = ref(null);
    const availableSlots = ref([]);
    const loadingSlots = ref(false);
    const events = ref([]);

    const weekdays = ['일', '월', '화', '수', '목', '금', '토'];

    const currentMonthYear = computed(() => {
      const year = currentDate.value.getFullYear();
      const month = currentDate.value.getMonth() + 1;
      return `${year}년 ${month}월`;
    });

    const calendarDays = computed(() => {
      const year = currentDate.value.getFullYear();
      const month = currentDate.value.getMonth();
      const firstDay = new Date(year, month, 1);
      const lastDay = new Date(year, month + 1, 0);
      const daysInMonth = lastDay.getDate();
      const startDayOfWeek = firstDay.getDay();

      const days = [];

      // 이전 달
      const prevMonthLastDay = new Date(year, month, 0).getDate();
      for (let i = startDayOfWeek - 1; i >= 0; i--) {
        const date = new Date(year, month - 1, prevMonthLastDay - i);
        days.push({
          date: new Date(date),
          day: prevMonthLastDay - i,
          isCurrentMonth: false,
          isSelected: false,
          hasEvents: false,
        });
      }

      // 현재 달
      for (let day = 1; day <= daysInMonth; day++) {
        const date = new Date(year, month, day);
        const dateOnly = new Date(date);
        dateOnly.setHours(0, 0, 0, 0);
        let isSelected = false;
        if (selectedDate.value) {
          const selectedDateOnly = new Date(selectedDate.value);
          selectedDateOnly.setHours(0, 0, 0, 0);
          isSelected = dateOnly.getTime() === selectedDateOnly.getTime();
        }
        const hasEvents = hasEventsOnDate(dateOnly);
        days.push({
          date: dateOnly,
          day,
          isCurrentMonth: true,
          isSelected,
          hasEvents,
        });
      }

      // 다음 달
      const remainingDays = 42 - days.length;
      for (let day = 1; day <= remainingDays; day++) {
        const date = new Date(year, month + 1, day);
        days.push({
          date: new Date(date),
          day,
          isCurrentMonth: false,
          isSelected: false,
          hasEvents: false,
        });
      }

      return days;
    });

    const hasEventsOnDate = (date) => {
      const dateOnly = new Date(date);
      dateOnly.setHours(0, 0, 0, 0);
      return events.value.some(event => {
        const eventDate = new Date(event.startTime);
        eventDate.setHours(0, 0, 0, 0);
        return eventDate.getTime() === dateOnly.getTime();
      });
    };

    const loadEvents = async () => {
      if (!props.selectedUser) return;
      try {
        const year = currentDate.value.getFullYear();
        const month = currentDate.value.getMonth();
        const startDate = new Date(year, month, 1);
        const endDate = new Date(year, month + 1, 0);

        const response = await calendarApi.getUserAvailableSlots(
          props.selectedUser.emailId,
          startDate.toISOString().split('T')[0]
        );
        // 실제로는 events API를 호출해야 하지만, available-slots로 대체
        events.value = [];
      } catch (error) {
        console.error('일정 로드 실패:', error);
      }
    };

    const loadAvailableSlots = async (date) => {
      if (!props.selectedUser || !date) return;
      loadingSlots.value = true;
      try {
        // 로컬 날짜를 그대로 사용 (toISOString()은 UTC로 변환하므로 날짜가 하루 밀릴 수 있음)
        const year = date.getFullYear();
        const month = String(date.getMonth() + 1).padStart(2, '0');
        const day = String(date.getDate()).padStart(2, '0');
        const dateStr = `${year}-${month}-${day}`;
        const response = await calendarApi.getUserAvailableSlots(
          props.selectedUser.emailId,
          dateStr,
          props.durationMinutes
        );
        if (response.data.success) {
          availableSlots.value = response.data.data;
        }
      } catch (error) {
        console.error('시간대 로드 실패:', error);
        availableSlots.value = [];
      } finally {
        loadingSlots.value = false;
      }
    };

    const previousMonth = () => {
      currentDate.value = new Date(currentDate.value.getFullYear(), currentDate.value.getMonth() - 1, 1);
      loadEvents();
    };

    const nextMonth = () => {
      currentDate.value = new Date(currentDate.value.getFullYear(), currentDate.value.getMonth() + 1, 1);
      loadEvents();
    };

    const selectDate = (date) => {
      if (!date) return;
      const dateOnly = new Date(date);
      dateOnly.setHours(0, 0, 0, 0);
      selectedDate.value = dateOnly;
      selectedSlot.value = null;
      loadAvailableSlots(dateOnly);
    };

    const selectTimeSlot = (slot) => {
      if (!slot.available) return;
      selectedSlot.value = slot;
      
      // slot.startTime은 백엔드에서 온 LocalDateTime 문자열 (예: "2025-12-30T14:00:00")
      // 또는 이미 Date 객체일 수 있음
      let startTimeStr;
      if (slot.startTime instanceof Date) {
        // Date 객체인 경우 로컬 시간으로 변환
        const year = slot.startTime.getFullYear();
        const month = String(slot.startTime.getMonth() + 1).padStart(2, '0');
        const day = String(slot.startTime.getDate()).padStart(2, '0');
        const hours = String(slot.startTime.getHours()).padStart(2, '0');
        const minutes = String(slot.startTime.getMinutes()).padStart(2, '0');
        const seconds = String(slot.startTime.getSeconds()).padStart(2, '0');
        startTimeStr = `${year}-${month}-${day}T${hours}:${minutes}:${seconds}`;
      } else if (typeof slot.startTime === 'string') {
        // 문자열인 경우 그대로 사용 (백엔드에서 온 LocalDateTime 형식)
        // "2025-12-30T14:00:00" 형식이면 그대로 사용
        startTimeStr = slot.startTime;
      } else {
        // 기타 경우 Date로 변환 시도
        const date = new Date(slot.startTime);
        const year = date.getFullYear();
        const month = String(date.getMonth() + 1).padStart(2, '0');
        const day = String(date.getDate()).padStart(2, '0');
        const hours = String(date.getHours()).padStart(2, '0');
        const minutes = String(date.getMinutes()).padStart(2, '0');
        const seconds = String(date.getSeconds()).padStart(2, '0');
        startTimeStr = `${year}-${month}-${day}T${hours}:${minutes}:${seconds}`;
      }
      
      emit('time-selected', startTimeStr);
    };

    const isSelectedSlot = (slot) => {
      if (!selectedSlot.value) return false;
      // 시간 비교를 위해 ISO 문자열로 변환하여 비교
      const selectedTime = selectedSlot.value.startTime instanceof Date
        ? selectedSlot.value.startTime.toISOString()
        : new Date(selectedSlot.value.startTime).toISOString();
      const slotTime = slot.startTime instanceof Date
        ? slot.startTime.toISOString()
        : new Date(slot.startTime).toISOString();
      return selectedTime === slotTime;
    };

    const formatTime = (dateTime) => {
      const date = new Date(dateTime);
      return date.toLocaleTimeString('ko-KR', { hour: '2-digit', minute: '2-digit' });
    };

    const formatSelectedDate = () => {
      if (!selectedDate.value) return '';
      const year = selectedDate.value.getFullYear();
      const month = selectedDate.value.getMonth() + 1;
      const day = selectedDate.value.getDate();
      return `${year}년 ${month}월 ${day}일`;
    };

    watch(() => props.selectedUser, (newUser) => {
      if (newUser) {
        loadEvents();
        selectedDate.value = null;
        selectedSlot.value = null;
        availableSlots.value = [];
      }
    });

    watch(() => [props.durationMinutes, props.selectedUser], () => {
      // durationMinutes가 변경되면 현재 선택된 날짜의 시간대를 다시 로드
      if (selectedDate.value && props.selectedUser) {
        loadAvailableSlots(selectedDate.value);
      }
    });

    return {
      currentDate,
      selectedDate,
      selectedSlot,
      availableSlots,
      loadingSlots,
      weekdays,
      currentMonthYear,
      calendarDays,
      previousMonth,
      nextMonth,
      selectDate,
      selectTimeSlot,
      isSelectedSlot,
      formatTime,
      formatSelectedDate,
    };
  },
};
</script>

<style scoped>
.receiver-calendar {
  margin-top: 1.5rem;
  padding-top: 1.5rem;
  border-top: 2px solid #e5e7eb;
}

.receiver-calendar h4 {
  margin: 0 0 1rem 0;
  font-size: 1.125rem;
  font-weight: 600;
  color: #111827;
}

.calendar-mini {
  border: 2px solid #e5e7eb;
  border-radius: 12px;
  overflow: hidden;
  background: white;
}

.calendar-header-mini {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0.75rem;
  background: #f9fafb;
  border-bottom: 1px solid #e5e7eb;
}

.month-year {
  font-weight: 600;
  color: #111827;
  font-size: 0.875rem;
}

.nav-button-mini {
  background: white;
  border: 1px solid #e5e7eb;
  padding: 0.25rem 0.5rem;
  border-radius: 4px;
  cursor: pointer;
  font-size: 0.875rem;
  color: #374151;
  transition: all 0.2s;
}

.nav-button-mini:hover {
  background: #f3f4f6;
}

.calendar-grid-mini {
  display: grid;
  grid-template-columns: repeat(7, 1fr);
}

.weekdays-mini {
  display: contents;
}

.weekday-mini {
  padding: 0.5rem;
  text-align: center;
  font-weight: 600;
  color: #6b7280;
  font-size: 0.75rem;
  background: #f9fafb;
  border-bottom: 1px solid #e5e7eb;
}

.days-mini {
  display: contents;
}

.day-mini {
  min-height: 40px;
  border: 1px solid #e5e7eb;
  padding: 0.25rem;
  cursor: pointer;
  transition: all 0.2s;
  background: white;
  display: flex;
  align-items: center;
  justify-content: center;
}

.day-mini:hover {
  background: #f9fafb;
}

.day-mini.other-month {
  background: #f9fafb;
  color: #9ca3af;
}

.day-mini.selected {
  background: rgba(102, 126, 234, 0.1);
  border: 2px solid #667eea;
}

.day-mini.has-events {
  position: relative;
}

.day-mini.has-events::after {
  content: '';
  position: absolute;
  bottom: 2px;
  left: 50%;
  transform: translateX(-50%);
  width: 4px;
  height: 4px;
  background: #667eea;
  border-radius: 50%;
}

.day-number-mini {
  font-size: 0.75rem;
  font-weight: 500;
  color: #111827;
}

.time-slots {
  margin-top: 1.5rem;
}

.time-slots h5 {
  margin: 0 0 1rem 0;
  font-size: 1rem;
  font-weight: 600;
  color: #111827;
}

.loading,
.no-slots {
  text-align: center;
  padding: 1rem;
  color: #6b7280;
  font-size: 0.875rem;
}

.slots-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(80px, 1fr));
  gap: 0.5rem;
  max-height: 300px;
  overflow-y: auto;
}

.time-slot-button {
  padding: 0.5rem;
  border: 2px solid #e5e7eb;
  border-radius: 8px;
  background: white;
  cursor: pointer;
  font-size: 0.875rem;
  transition: all 0.2s;
}

.time-slot-button.available:hover {
  border-color: #667eea;
  background: rgba(102, 126, 234, 0.05);
}

.time-slot-button.selected {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border-color: #667eea;
}

.time-slot-button:disabled {
  background: #f3f4f6;
  color: #9ca3af;
  cursor: not-allowed;
  opacity: 0.5;
}
</style>

