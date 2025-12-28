package com.pmds2.oneonone.config;

import com.pmds2.oneonone.entity.CalendarEvent;
import com.pmds2.oneonone.entity.User;
import com.pmds2.oneonone.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final OneOnOneNoteRepository noteRepository;
    private final OneOnOneAvailableTimeRepository availableTimeRepository;
    private final OneOnOneRepository oneOnOneRepository;
    private final CalendarEventRepository calendarEventRepository;

    @Value("${data.init.reset:false}")
    private boolean resetData;

    @Override
    public void run(String... args) {
        if (resetData || userRepository.count() == 0) {
            if (resetData) {
                System.out.println("데이터 초기화 모드: 기존 데이터를 삭제하고 새로 생성합니다.");
                // 외래키 제약 조건을 고려하여 역순으로 삭제
                noteRepository.deleteAll();
                availableTimeRepository.deleteAll();
                oneOnOneRepository.deleteAll();
                calendarEventRepository.deleteAll();
                userRepository.deleteAll();
            }
            initializeUsers();
            initializeCalendarEvents();
        }
    }

    private void initializeUsers() {
        List<User> users = Arrays.asList(
                createUser("BU001", "EMP001", 0, "test1", "홍길동", "테스트회사", "DEPT001", "개발팀", "G3", 30),
                createUser("BU001", "EMP002", 0, "test2", "김철수", "테스트회사", "DEPT001", "개발팀", "G4", 28),
                createUser("BU001", "EMP003", 0, "test3", "이영희", "테스트회사", "DEPT002", "기획팀", "G5", 32),
                createUser("BU001", "EMP004", 0, "test4", "박민수", "테스트회사", "DEPT002", "기획팀", "G3", 35),
                createUser("BU001", "EMP005", 0, "test5", "정수진", "테스트회사", "DEPT003", "디자인팀", "G4", 29),
                createUser("BU002", "EMP006", 0, "test6", "최동현", "테스트회사2", "DEPT004", "마케팅팀", "G3", 31),
                createUser("BU002", "EMP007", 0, "test7", "한소영", "테스트회사2", "DEPT004", "마케팅팀", "G5", 27),
                createUser("BU002", "EMP008", 0, "test8", "강태우", "테스트회사2", "DEPT005", "영업팀", "G4", 33),
                // 올리브네트웍스 그룹HR정보팀
                createUser("E10BU", "EMP009", 0, "ons1", "정세권", "올리브네트웍스", "DEPT006", "그룹HR정보팀", "G3", 30),
                createUser("E10BU", "EMP010", 0, "ons2", "황지원", "올리브네트웍스", "DEPT006", "그룹HR정보팀", "G4", 28),
                createUser("E10BU", "EMP011", 0, "ons3", "김정은", "올리브네트웍스", "DEPT006", "그룹HR정보팀", "G5", 32),
                createUser("E10BU", "EMP012", 0, "ons4", "김다슬", "올리브네트웍스", "DEPT006", "그룹HR정보팀", "G3", 29),
                createUser("E10BU", "EMP013", 0, "ons5", "김지혜", "올리브네트웍스", "DEPT006", "그룹HR정보팀", "G4", 31),
                createUser("E10BU", "EMP014", 0, "ons6", "이지혜", "올리브네트웍스", "DEPT006", "그룹HR정보팀", "G3", 27),
                createUser("E10BU", "EMP015", 0, "ons7", "최용환", "올리브네트웍스", "DEPT006", "그룹HR정보팀", "G5", 35),
                createUser("E10BU", "EMP016", 0, "ons8", "이주용", "올리브네트웍스", "DEPT006", "그룹HR정보팀", "G4", 33),
                createUser("E10BU", "EMP017", 0, "ons9", "장선희", "올리브네트웍스", "DEPT006", "그룹HR정보팀", "G3", 30),
                createUser("E10BU", "EMP018", 0, "ons10", "이아영", "올리브네트웍스", "DEPT006", "그룹HR정보팀", "G4", 28),
                createUser("E10BU", "EMP019", 0, "ons11", "최창원", "올리브네트웍스", "DEPT006", "그룹HR정보팀", "G5", 32),
                createUser("E10BU", "EMP020", 0, "ons12", "서예진", "올리브네트웍스", "DEPT006", "그룹HR정보팀", "G3", 29),
                createUser("E10BU", "EMP021", 0, "ons13", "최승익", "올리브네트웍스", "DEPT006", "그룹HR정보팀", "G4", 31),
                createUser("E10BU", "EMP022", 0, "ons14", "김학범", "올리브네트웍스", "DEPT006", "그룹HR정보팀", "G3", 27),
                createUser("E10BU", "EMP023", 0, "ons15", "지경환", "올리브네트웍스", "DEPT006", "그룹HR정보팀", "G5", 35),
                createUser("E10BU", "EMP024", 0, "ons16", "송재호", "올리브네트웍스", "DEPT006", "그룹HR정보팀", "G4", 33),
                createUser("E10BU", "EMP025", 0, "ons17", "이인", "올리브네트웍스", "DEPT006", "그룹HR정보팀", "G3", 30),
                createUser("E10BU", "EMP026", 0, "ons18", "고가빈", "올리브네트웍스", "DEPT006", "그룹HR정보팀", "G4", 28),
                createUser("E10BU", "EMP027", 0, "ons19", "이진휘", "올리브네트웍스", "DEPT006", "그룹HR정보팀", "G5", 32)
        );

        userRepository.saveAll(users);
    }

    private User createUser(String bu, String emplid, Integer rcd, String emailId, 
                           String name, String companyName, String deptId, 
                           String deptName, String position, Integer age) {
        User user = new User();
        user.setBu(bu);
        user.setEmplid(emplid);
        user.setRcd(rcd);
        user.setEmailId(emailId);
        user.setName(name);
        user.setCompanyName(companyName);
        user.setDeptId(deptId);
        user.setDeptName(deptName);
        user.setPosition(position);
        user.setAge(age);
        return user;
    }

    private void initializeCalendarEvents() {
        List<User> users = userRepository.findAll();
        Random random = new Random();
        List<CalendarEvent> events = new ArrayList<>();

        // 2025년 12월과 2026년 1월
        LocalDate[] months = {
                LocalDate.of(2025, 12, 1),
                LocalDate.of(2026, 1, 1)
        };

        String[] meetingTitles = {
                "팀 회의", "프로젝트 회의", "기획 회의", "리뷰 회의", "스프린트 회의",
                "디자인 리뷰", "코드 리뷰", "클라이언트 미팅", "제품 회의", "전략 회의"
        };

        String[] personalTitles = {
                "의사 예약", "점심 약속", "개인 업무", "교육", "세미나"
        };

        String[] oneOnOneTitles = {
                "1on1 with 홍길동", "1on1 with 김철수", "1on1 with 이영희",
                "멘토링", "피드백 미팅"
        };

        for (User user : users) {
            for (LocalDate monthStart : months) {
                // 각 달의 모든 날짜에 대해 랜덤하게 일정 생성
                LocalDate currentDate = monthStart;
                while (currentDate.getMonth() == monthStart.getMonth()) {
                    // 주말 제외 (토요일=6, 일요일=7)
                    int dayOfWeek = currentDate.getDayOfWeek().getValue();
                    if (dayOfWeek != 6 && dayOfWeek != 7) {
                        // 하루에 0~3개의 일정 랜덤 생성
                        int eventCount = random.nextInt(4);
                        for (int i = 0; i < eventCount; i++) {
                            CalendarEvent event = createRandomEvent(user, currentDate, random, meetingTitles, personalTitles, oneOnOneTitles);
                            if (event != null) {
                                events.add(event);
                            }
                        }
                    }
                    currentDate = currentDate.plusDays(1);
                }
            }
        }

        calendarEventRepository.saveAll(events);
        System.out.println("캘린더 일정 " + events.size() + "개 생성 완료");
    }

    private CalendarEvent createRandomEvent(User user, LocalDate date, Random random,
                                            String[] meetingTitles, String[] personalTitles, String[] oneOnOneTitles) {
        CalendarEvent event = new CalendarEvent();
        event.setUser(user);

        // 일정 종류 랜덤 선택
        CalendarEvent.EventType[] types = CalendarEvent.EventType.values();
        CalendarEvent.EventType eventType = types[random.nextInt(types.length)];
        event.setEventType(eventType);

        // 일정 종류에 따라 제목 설정
        switch (eventType) {
            case MEETING:
                event.setTitle(meetingTitles[random.nextInt(meetingTitles.length)]);
                event.setDescription("회의 일정");
                break;
            case ONE_ON_ONE:
                event.setTitle(oneOnOneTitles[random.nextInt(oneOnOneTitles.length)]);
                event.setDescription("1on1 미팅");
                break;
            case PERSONAL:
                event.setTitle(personalTitles[random.nextInt(personalTitles.length)]);
                event.setDescription("개인 일정");
                break;
            default:
                event.setTitle("기타 일정");
                event.setDescription("기타");
        }

        // 8시~18시 사이 랜덤 시간 (30분 단위)
        int startHour = 8 + random.nextInt(10); // 8~17시
        int startMinute = random.nextBoolean() ? 0 : 30; // 0분 또는 30분
        LocalTime startTime = LocalTime.of(startHour, startMinute);

        // 일정 길이: 30분, 1시간, 1.5시간 중 랜덤
        int[] durations = {30, 60, 90};
        int duration = durations[random.nextInt(durations.length)];

        LocalDateTime startDateTime = date.atTime(startTime);
        LocalDateTime endDateTime = startDateTime.plusMinutes(duration);

        // 18시를 넘지 않도록 조정
        if (endDateTime.toLocalTime().isAfter(LocalTime.of(18, 0))) {
            endDateTime = date.atTime(18, 0);
            startDateTime = endDateTime.minusMinutes(duration);
        }

        event.setStartTime(startDateTime);
        event.setEndTime(endDateTime);
        event.setLocation("회의실 " + (random.nextInt(5) + 1));

        return event;
    }
}

