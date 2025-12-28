<template>
  <div class="calendar-container">
    <div class="calendar-header">
      <button @click="previousMonth" class="nav-button">←</button>
      <h3>{{ currentMonthYear }}</h3>
      <button @click="nextMonth" class="nav-button">→</button>
      <button @click="showEventForm = true" class="add-event-button">+ 일정 추가</button>
    </div>
    <div class="calendar-grid">
      <div class="calendar-weekdays">
        <div v-for="day in weekdays" :key="day" class="weekday">{{ day }}</div>
      </div>
      <div class="calendar-days">
        <div
          v-for="(day, index) in calendarDays"
          :key="index"
          :class="['calendar-day', { 'other-month': !day.isCurrentMonth, 'today': day.isToday }]"
          @click="selectDate(day.date)"
        >
          <span class="day-number">{{ day.day }}</span>
          <div class="day-events">
            <div
              v-for="event in day.events"
              :key="event.id"
              @click.stop="viewEvent(event)"
              :class="['event-dot', getEventTypeClass(event.eventType)]"
              :title="event.title"
            >
              {{ event.title }}
            </div>
          </div>
        </div>
      </div>
    </div>
    <div v-if="selectedDateEvents.length > 0" class="selected-date-events">
      <h4>{{ formatSelectedDate() }} 일정</h4>
      <div class="events-list">
        <div
          v-for="event in selectedDateEvents"
          :key="event.id"
          @click="viewEvent(event)"
          class="event-item"
        >
          <span :class="['event-type-badge', getEventTypeClass(event.eventType)]">
            {{ getEventTypeText(event.eventType) }}
          </span>
          <span class="event-time">{{ formatTime(event.startTime) }} - {{ formatTime(event.endTime) }}</span>
          <span class="event-title">{{ event.title }}</span>
        </div>
      </div>
    </div>
    <EventForm
      v-if="showEventForm"
      :event="editingEvent"
      :selected-date="selectedDateForForm"
      @close="closeEventForm"
      @saved="loadEvents"
    />
    <EventDetail
      v-if="selectedEvent"
      :event="selectedEvent"
      @close="selectedEvent = null"
      @updated="loadEvents"
      @deleted="loadEvents"
    />
  </div>
</template>

<script>
import { ref, computed, onMounted } from 'vue';
import { calendarApi } from '../api/calendar';
import EventForm from './EventForm.vue';
import EventDetail from './EventDetail.vue';

export default {
  name: 'Calendar',
  components: {
    EventForm,
    EventDetail,
  },
  setup() {
    const currentDate = ref(new Date());
    const events = ref([]);
    const loading = ref(false);
    const showEventForm = ref(false);
    const editingEvent = ref(null);
    const selectedDateForForm = ref(null);
    const selectedEvent = ref(null);
    const selectedDate = ref(null);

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

      const today = new Date();
      today.setHours(0, 0, 0, 0);

      const days = [];

      // 이전 달의 마지막 날들
      const prevMonthLastDay = new Date(year, month, 0).getDate();
      for (let i = startDayOfWeek - 1; i >= 0; i--) {
        const date = new Date(year, month - 1, prevMonthLastDay - i);
        days.push({
          date: new Date(date),
          day: prevMonthLastDay - i,
          isCurrentMonth: false,
          isToday: false,
          events: getEventsForDate(date),
        });
      }

      // 현재 달의 날들
      for (let day = 1; day <= daysInMonth; day++) {
        const date = new Date(year, month, day);
        const dateOnly = new Date(date);
        dateOnly.setHours(0, 0, 0, 0);
        days.push({
          date: dateOnly,
          day,
          isCurrentMonth: true,
          isToday: dateOnly.getTime() === today.getTime(),
          events: getEventsForDate(date),
        });
      }

      // 다음 달의 첫 날들 (캘린더를 42칸으로 채우기)
      const remainingDays = 42 - days.length;
      for (let day = 1; day <= remainingDays; day++) {
        const date = new Date(year, month + 1, day);
        days.push({
          date: new Date(date),
          day,
          isCurrentMonth: false,
          isToday: false,
          events: getEventsForDate(date),
        });
      }

      return days;
    });

    const selectedDateEvents = computed(() => {
      if (!selectedDate.value) return [];
      return events.value.filter(event => {
        const eventDate = new Date(event.startTime);
        eventDate.setHours(0, 0, 0, 0);
        return eventDate.getTime() === selectedDate.value.getTime();
      });
    });

    const getEventsForDate = (date) => {
      const dateOnly = new Date(date);
      dateOnly.setHours(0, 0, 0, 0);
      return events.value.filter(event => {
        const eventDate = new Date(event.startTime);
        eventDate.setHours(0, 0, 0, 0);
        return eventDate.getTime() === dateOnly.getTime();
      }).slice(0, 3); // 최대 3개만 표시
    };

    const loadEvents = async () => {
      loading.value = true;
      try {
        const year = currentDate.value.getFullYear();
        const month = currentDate.value.getMonth();
        const startDate = new Date(year, month, 1);
        const endDate = new Date(year, month + 1, 0);

        const response = await calendarApi.getUserEvents(
          startDate.toISOString().split('T')[0],
          endDate.toISOString().split('T')[0]
        );

        if (response.data.success) {
          events.value = response.data.data;
        }
      } catch (error) {
        console.error('일정 로드 실패:', error);
      } finally {
        loading.value = false;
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
      selectedDate.value = date;
      selectedDateForForm.value = date;
    };

    const viewEvent = (event) => {
      selectedEvent.value = event;
    };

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

    const closeEventForm = () => {
      showEventForm.value = false;
      editingEvent.value = null;
      selectedDateForForm.value = null;
    };

    onMounted(() => {
      loadEvents();
    });

    return {
      currentDate,
      events,
      loading,
      showEventForm,
      editingEvent,
      selectedDateForForm,
      selectedEvent,
      selectedDate,
      weekdays,
      currentMonthYear,
      calendarDays,
      selectedDateEvents,
      previousMonth,
      nextMonth,
      selectDate,
      viewEvent,
      getEventTypeClass,
      getEventTypeText,
      formatTime,
      formatSelectedDate,
      closeEventForm,
      loadEvents,
    };
  },
};
</script>

<style scoped>
.calendar-container {
  background: rgba(255, 255, 255, 0.9);
  backdrop-filter: blur(20px);
  border-radius: 24px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.1);
  padding: 2rem;
}

.calendar-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 1.5rem;
  gap: 1rem;
}

.calendar-header h3 {
  margin: 0;
  flex: 1;
  text-align: center;
  font-size: 1.5rem;
  font-weight: 700;
  color: #111827;
}

.nav-button {
  background: #f3f4f6;
  border: none;
  padding: 0.5rem 1rem;
  border-radius: 8px;
  cursor: pointer;
  font-size: 1.25rem;
  color: #374151;
  transition: all 0.3s;
}

.nav-button:hover {
  background: #e5e7eb;
}

.add-event-button {
  padding: 0.5rem 1rem;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border: none;
  border-radius: 8px;
  cursor: pointer;
  font-size: 0.875rem;
  font-weight: 600;
  transition: all 0.3s;
  box-shadow: 0 2px 8px rgba(102, 126, 234, 0.3);
}

.add-event-button:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.4);
}

.calendar-grid {
  border: 2px solid #e5e7eb;
  border-radius: 12px;
  overflow: hidden;
}

.calendar-weekdays {
  display: grid;
  grid-template-columns: repeat(7, 1fr);
  background: #f9fafb;
  border-bottom: 2px solid #e5e7eb;
}

.weekday {
  padding: 0.75rem;
  text-align: center;
  font-weight: 600;
  color: #6b7280;
  font-size: 0.875rem;
}

.calendar-days {
  display: grid;
  grid-template-columns: repeat(7, 1fr);
}

.calendar-day {
  min-height: 100px;
  border: 1px solid #e5e7eb;
  padding: 0.5rem;
  cursor: pointer;
  transition: all 0.2s;
  background: white;
}

.calendar-day:hover {
  background: #f9fafb;
}

.calendar-day.other-month {
  background: #f9fafb;
  color: #9ca3af;
}

.calendar-day.today {
  background: rgba(102, 126, 234, 0.1);
  border: 2px solid #667eea;
}

.day-number {
  display: block;
  font-weight: 600;
  margin-bottom: 0.25rem;
  color: #111827;
}

.day-events {
  display: flex;
  flex-direction: column;
  gap: 0.25rem;
  margin-top: 0.25rem;
}

.event-dot {
  font-size: 0.7rem;
  padding: 0.125rem 0.375rem;
  border-radius: 4px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  cursor: pointer;
  transition: all 0.2s;
}

.event-dot:hover {
  transform: scale(1.05);
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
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

.selected-date-events {
  margin-top: 1.5rem;
  padding-top: 1.5rem;
  border-top: 2px solid #e5e7eb;
}

.selected-date-events h4 {
  margin: 0 0 1rem 0;
  font-size: 1.125rem;
  font-weight: 600;
  color: #111827;
}

.events-list {
  display: flex;
  flex-direction: column;
  gap: 0.75rem;
}

.event-item {
  display: flex;
  align-items: center;
  gap: 0.75rem;
  padding: 0.75rem;
  background: #f9fafb;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.2s;
}

.event-item:hover {
  background: #f3f4f6;
  transform: translateX(4px);
}

.event-type-badge {
  padding: 0.25rem 0.5rem;
  border-radius: 6px;
  font-size: 0.75rem;
  font-weight: 600;
  white-space: nowrap;
}

.event-time {
  font-size: 0.875rem;
  color: #6b7280;
  min-width: 120px;
}

.event-title {
  flex: 1;
  font-weight: 500;
  color: #111827;
}
</style>

