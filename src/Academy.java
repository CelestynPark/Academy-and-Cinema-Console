
public class Academy {
	private Student[] students;
	private Course[] courses;
	private Enrollment[] enrollments;
	
	private int studentCount;
	private int courseCount;
	private int enrollmentCount;
	
	private int nextStudentId;
	private int nextCourseId;
	
	public Academy() {
		this.students = new Student[8];
		this.courses = new Course[8];
		this.enrollments = new Enrollment[16];
		
		this.studentCount = 0;
		this.courseCount = 0;
		this.enrollmentCount = 0;
		
		this.nextStudentId = 1;
		this.nextCourseId = 1;
	}
	
	private void growStudents() {
		Student[] next = new Student[students.length * 2];
		for (int i = 0; i < studentCount; i++) next[i] = students[i];
		students = next;
	}
	
	private void growCourses() {
		Course[] next = new Course[courses.length * 2];
		for (int i = 0; i < courseCount; i++) next[i] = courses[i];
		courses = next;
	}
	
	private void growEnrollments() {
		Enrollment[] next = new Enrollment[enrollments.length * 2];
		for (int i = 0; i < enrollmentCount; i++) next[i] = enrollments[i];
		enrollments = next;
	}
	
	public Student addStudent(String name) {
		if (studentCount >= students.length) growStudents();
		Student s = new Student(nextStudentId++, name);
		students[studentCount++] = s;
		return s;
	}
	
	public Course addCourse(String title, String category, String level, int maxSeats) {
		if (courseCount >= courses.length) growCourses();
		Course c = new Course(nextCourseId++, title, category, level, maxSeats);
		courses[courseCount++] = c;
		return c;
	}
	
	public Student getStudentById(int id) {
		for (int i = 0; i < studentCount; i++) {
			if (students[i].getId() == id) return students[i];
		}
		return null;
	}
	
	public Course getCourseById(int id) {
		for (int i = 0; i < courseCount; i++) {
			if (courses[i].getId() == id) return courses[i];
		}
		return null;
	}
	
	public Enrollment findEnrollment(int studentId, int courseId) {
		for (int i = 0; i < enrollmentCount; i++) {
			Enrollment e = enrollments[i];
			if (e.getStudentId() == studentId && e.getCourseId() == courseId) return e;
		}
		return null;
	}
	
	public int countActiveByCourse(int courseId) {
		int count = 0;
		for (int i = 0; i < enrollmentCount; i++) {
			Enrollment e = enrollments[i];
			if (e.getCourseId() == courseId && e.isActive()) count++;
		}
		return count;
	}
	
	public boolean enroll(int studentId, int courseId) {
		Student s = getStudentById(studentId);
		Course c = getCourseById(courseId);
		if (s == null || c == null) return false;
		
		Enrollment existing = findEnrollment(studentId, courseId);
		if (existing != null) {
			if (existing.isActive()) return false;
			if (countActiveByCourse(courseId) >= c.getMaxSeats()) return false;
			existing.activate();
			return true;
		}
		
		if (countActiveByCourse(courseId) >= c.getMaxSeats()) return false;
		
		if (enrollmentCount >= enrollments.length) growEnrollments();
		enrollments[enrollmentCount++] = new Enrollment(studentId, courseId);
		return true;
	}
	
	public boolean cancelEnrollment(int studentId, int courseId) {
		Enrollment e = findEnrollment(studentId, courseId);
		if (e == null) return false;
		if (!e.isActive()) return false;
		e.deactivate();
		return true;
	}
	
	public boolean setScore(int studentId, int courseId, int score) {
		Enrollment e = findEnrollment(studentId, courseId);
		if (e == null || e.isActive()) return false;
		return e.setScore(score);
	}
	
	public void listStudents() {
		if (studentCount == 0) {
			System.out.println("등록된 학생이 없습니다.");
			return;
		}
		for (int i = 0; i < studentCount; i++) {
			Student s = students[i];
			System.out.println(s.getId() + " | " + s.getName());
			}
		}
	
	public void listCourses() {
		if (courseCount == 0) {
			System.out.println("등록된 과정이 없습니다.");
			return;
		}
		for (int i = 0; i < courseCount; i++) {
			Course c = courses[i];
			int current = countActiveByCourse(c.getId());
			System.out.println(
					c.getId() + " | " + c.getTitle()
							  + " | " + c.getCategory() + "/" + c.getLevel()
							  + " | 정원 " + current + "/" + c.getMaxSeats()
			);
		}
	}
	
	public void listEnrollmentsByStudent(int studentId) {
		Student s = getStudentById(studentId);
		if (s == null) {
			System.out.println("학생 ID가 유효하지 않습니다.");
			return;
		}
		
		int printed = 0;
		for (int i = 0; i < enrollmentCount; i++) {
			Enrollment e = enrollments[i];
			if (e.getStudentId() == studentId && e.isActive()) {
				Course c = getCourseById(e.getCourseId());
				String title = c == null ? "알 수 없음" : c.getTitle();
				String tag = c == null ? "" : (c.getCategory() + "/" + c.getLevel());
				String scoreText = e.hasScore() ? String.valueOf(e.getScore()) : "미입력";
				
				System.out.println("과정 " + e.getCourseId() + " | " + title + " | " + tag + " | 점수 " + scoreText);
				printed++;
			}
		}
		
		if (printed == 0) System.out.println("수강 내역이 없습니다.");
	}
	
	public void listEnrollmentByCourse(int courseId) {
		Course c = getCourseById(courseId);
		if (c == null) {
			System.out.println("과정 ID가 유효하지 않습니다.");
			return;
		}
		
		int printed = 0;
		for (int i = 0; i < enrollmentCount; i++) {
			Enrollment e = enrollments[i];
			if (e.getCourseId() == courseId && e.isActive()) {
				Student s = getStudentById(e.getStudentId());
				String name = s == null ? "알 수 없음" : s.getName();
				String scoreText = e.hasScore() ? String.valueOf(e.getScore()) : "미입력";
				
				System.out.println("학생 " + e.getStudentId() + " | " + name + " | 점수" + scoreText);
				printed++;
			}
		}
		
		if (printed == 0) System.out.println("수강생이 없습니다.");
	}
	
	public void showCourseStats(int courseId) {
		Course c = getCourseById(courseId);
		if (c == null) {
			System.out.println("과정 ID가 유효하지 않습니다.");
			return;
		}
		
		int enrolled = 0;
		int scored = 0;
		int sum = 0;
		int min = 101;
		int max = -1;
		
		for (int i = 0; i < enrollmentCount; i++) {
			Enrollment e = enrollments[i];
			if (e.getCourseId() == courseId && e.isActive()) {
				enrolled++;
				if (e.hasScore()) {
					int v = e.getScore();
					sum += v;
					scored++;
					if (v < min) min = v;
					if (v > max) max = v;
				}
			}
		}
		
		System.out.println("과정: " + c.getTitle() + " | " + c.getCategory() + "/" + c.getLevel());
		System.out.println("수강 인원: " + enrolled + "/" + c.getMaxSeats());
		
		if (scored == 0) {
			System.out.println("점수 입력 데이터가 없습니다.");
			return;
		}
		
		double avg = (double) sum / scored;
		System.out.println("점수 입력 인원: " + scored);
		System.out.println("평균: " + format2(avg));
		System.out.println("최고: " + max);
		System.out.println("최저: " + min);
	}
	
	public void showStudentStats(int studentId) {
		Student s = getStudentById(studentId);
		if (s == null) {
			System.out.println("학생 ID가 유효하지 않습니다.");
			return;
		}
		
		int enrolled = 0;
		int scored = 0;
		int sum = 0;
		int min = 101;
		int max = -1;
		
		for (int i = 0; i < enrollmentCount; i++) {
			Enrollment e = enrollments[i];
			if (e.getStudentId() == studentId && e.isActive()) {
				enrolled++;
				if (e.hasScore()) {
					int v = e.getScore();
					sum += v;
					scored++;
					if (v < min) min = v;
					if (v > max) max = v;
				}
			}
		}
		
		System.out.println("학생: " + s.getName() + " (ID " + s.getId() + ")");
		System.out.println("수강 과목 수: " + enrolled);
		
		if (scored == 0) {
			System.out.println("점수 입력 데이터가 없습니다.");
			return;
		}
		
		double avg = (double) sum / scored;
		System.out.println("점수 입력 과목 수: " + scored);
		System.out.println("평균: " + format2(avg));
		System.out.println("최고: " + max);
		System.out.println("최저: " + min);
	}
	
	public void searchStudentsByName(String keyword) {
		if (keyword == null) keyword = "";
		keyword = keyword.trim();
		if (keyword.length() == 0) {
			System.out.println("검색어가 비어 있습니다.");
			return;
		}
		
		int printed = 0;
		for (int i = 0; i < studentCount; i++) {
			Student s = students[i];
			if (s.getName().contains(keyword)) {
				System.out.println(s.getId() + " | " + s.getName());
				printed++;
			}
		}
		
		if (printed == 0) System.out.println("검색 결과가 없습니다.");
	}
	
	private String format2(double v) {
		long r = Math.round(v * 100.0);
		return String.valueOf(r / 100.0);
	}
}
