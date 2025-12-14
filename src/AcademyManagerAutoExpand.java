import java.util.Scanner;

public class AcademyManagerAutoExpand {
	private static void printMenu() {
		System.out.println("===========================");
		System.out.println("학원 수강/성적 관리 시스템 (자동 확장)");
		System.out.println("1. 학생 등록");
		System.out.println("2. 과정 등록");
		System.out.println("3. 학생 목록");
		System.out.println("4. 과정 목록");
		System.out.println("5. 수강 신청");
		System.out.println("6. 수강 취소");
		System.out.println("7. 학생별 수강/점수 조회");
		System.out.println("8. 과정별 수강생/점수 조회");
		System.out.println("9. 과정 통계(평균/최고/최저)");
		System.out.println("10. 학생 통계(평균/최고/최저)");
		System.out.println("11. 점수 입력/수정");
		System.out.println("12. 학생 이름 검색");
		System.out.println("0. 종료");
		System.out.println("===========================");
		System.out.println("메뉴 선택: ");
	}
	
	private static int readInt(Scanner sc) {
		while (!sc.hasNextInt()) {
			sc.next();
			System.out.print("숫자를 입력해 주세요: ");
		}
		return sc.nextInt();
	}
	
	private static String readToken(Scanner sc) {
		String t = sc.next();
		return t == null ? "" : t.trim();
	}
	
	public static void main(String[] args) {
		Scanner sc = new Scanner(System.in);
		Academy academy = new Academy();
		
		while (true) {
			printMenu();
			int menu = readInt(sc);
			
			if (menu == 0) {
				System.out.println("프로그램을 종료합니다.");
				break;
			}
			
			if (menu == 1) {
				System.out.print("학생 이름: ");
				String name = readToken(sc);
				Student s = academy.addStudent(name);
				System.out.println("학생 등록 완료: ID " + s.getId() + " | " + s.getName());
			} else if (menu == 2) {
				System.out.print("과정 이름: ");
				String title = readToken(sc);
				System.out.print("카테고리: ");
				String category = readToken(sc);
				System.out.print("레벨: ");
				String level = readToken(sc);
				System.out.print("정원: ");
				int maxSeats = readInt(sc);
				
				Course c = academy.addCourse(title,  category,  level,  maxSeats);
				System.out.println("과정 등록 완료 : ID " + c.getId() + " | " +  c.getTitle());
			} else if (menu == 3) {
				academy.listStudents();
			} else if (menu == 4) {
				academy.listCourses();
			} else if (menu == 5) {
				System.out.print("학생 ID: ");
				int studentId = readInt(sc);
				System.out.print("과정 ID: ");
				int courseId = readInt(sc);
				
				boolean ok = academy.enroll(studentId, courseId);
				System.out.println(ok ? "수강 신청 완료." : "수강 신청에 실패했습니다. ID/중복/정원을 확인해 주세요.");
			} else if (menu == 6) {
				System.out.print("학생 ID: ");
				int studentId = readInt(sc);
				System.out.print("과정 ID: ");
				int courseId = readInt(sc);
				
				boolean ok = academy.cancelEnrollment(studentId, courseId);
				System.out.println(ok ? "수강 취소 완료." : "수강 취소에 실패했습니다. 신청 여부를 확인해 주세요.");
			} else if (menu == 7) {
				System.out.print("학생 ID: ");
				int studentId = readInt(sc);
				academy.listEnrollmentsByStudent(studentId);
			} else if (menu == 8) {
				System.out.print("과정 ID: ");
				int courseId = readInt(sc);
				academy.listEnrollmentByCourse(courseId);
			} else if (menu == 9) {
				System.out.print("과정 ID: ");
				int courseId = readInt(sc);
				academy.showCourseStats(courseId);
			} else if (menu == 10) {
				System.out.print("학생 ID: ");
				int studentId = readInt(sc);
				academy.showStudentStats(studentId);
			} else if (menu == 11) {
				System.out.print("학생 ID: ");
				int studentId = readInt(sc);
				System.out.print("과정 ID: ");
				int courseId = readInt(sc);
				System.out.print("점수(0~100): ");
				int score = readInt(sc);
				
				boolean ok = academy.setScore(studentId, courseId, score);
				System.out.println(ok ? "점수 입력/수정 완료." : "점수 입력/수정에 실패했습니다. 수강 상태와 점수 범위를 확인해 주세요.");
			} else if (menu == 12) {
				System.out.print("이름 검색어: ");
				String kw = readToken(sc);
				academy.searchStudentsByName(kw);
			} else {
				System.out.println("잘못된 메뉴 번호입니다.");
			}
			
			System.out.println();
		}
		
		sc.close();
	}
}
