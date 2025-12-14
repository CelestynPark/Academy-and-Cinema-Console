import java.util.Scanner;

public class MovieReseravtionBranchDataApp {
	private static void printMenu() {
		System.out.println("============================");
		System.out.println("영화관 좌석 예매 (지점/날짜/회차)");
		System.out.println("1. 좌석 현황 보기");
		System.out.println("2. 좌석 예매");
		System.out.println("3. 예매 취소");
		System.out.println("4. 선택 컨텍스트 통계");
		System.out.println("5. 예매 내역 보기");
		System.out.println("6. 지점별 매출");
		System.out.println("7. 전체 매출");
		System.out.println("0. 종료");
		System.out.println("============================");
		System.out.print("메뉴 선택: ");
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
	
	private static int clamp(int v, int min, int max, int def) {
		if (v < min || v > max) return def;
		return v;
	}
	
	private static String[] readLabels(Scanner sc, String title, int min, int max, int def, String fallbackPrefix) {
		System.out.print(title + " 수 입력(" + min + "~" + max + ", 기본 " + def + "): ");
		int count = readInt(sc);
		count = clamp(count, min, max, def);
		
		String[] arr = new String[count];
		for (int i = 0; i < count; i++) {
			System.out.print(title + " 이름 " + (i + 1) + ": ");
			String v = readToken(sc);
			if (v.length() == 0) v = fallbackPrefix + (i + 1);
			arr[i] = v;
		}
		return arr;
	}
	
	private static int selectBranch(Scanner sc, BranchMovieSystem sys) {
		System.out.println();
		System.out.println("지점 선택");
		for (int i = 0; i < sys.getBranchCount(); i++) {
			System.out.println((i + 1) + ". " + sys.getBranchLabel(i));
		}
		System.out.print("번호 입력: ");
		int pick = readInt(sc) - 1;
		if (!sys.isValidBranch(pick)) {
			System.out.println("잘못된 지점 번호입니다.");
			return -1;
		}
		return pick;
	}
	
	private static int selectDate(Scanner sc, BranchMovieSystem sys) {
		System.out.println();
		System.out.println("날짜 선택");
		for (int i = 0; i < sys.getDateCount(); i++) {
			System.out.println((i + 1) + ". " + sys.getDateLabel(i));
		}
		System.out.print("번호 입력: ");
		int pick = readInt(sc) -1;
		if (!sys.isValidDate(pick)) {
			System.out.println("잘못된 날짜 번호입니다.");
			return -1;
		}
		return pick;
	}
	
	private static int selectShow(Scanner sc, BranchMovieSystem sys) {
		System.out.println();
		System.out.println("회차 선택");
		for (int i = 0; i < sys.getShowCount(); i++) {
			System.out.println((i + 1) + ". " + sys.getShowLabel(i));
		}
		System.out.print("번호 입력: ");
		int pick = readInt(sc) - 1;
		if (!sys.isValidShow(pick)) {
			System.out.println("잘못된 회차 번호입니다.");
			return -1;
		}
		return pick;
	}
	
	private static int[] selectContext(Scanner sc, BranchMovieSystem sys) {
		int b = selectBranch(sc, sys);
		if (b < 0) return null;
		int d = selectDate(sc, sys);
		if (d < 0) return null;
		int s = selectShow(sc, sys);
		if (s < 0) return null;
		return new int[]{b, d, s};
	}
	
	public static void main(String[] args) {
		Scanner sc = new Scanner(System.in);
		
		System.out.print("좌석 행 수 입력(기본 5): ");
		int rows = readInt(sc);
		System.out.print("좌석 열 수 입력(기본 5): ");
		int cols = readInt(sc);
		
		String[] branches = readLabels(sc, "지점", 1, 5, 2, "지점");
		String[] dates = readLabels(sc, "날짜", 1, 7, 3, "날짜");
		String[] shows = readLabels(sc, "회차", 1, 5, 3, "회차");
		
		BranchMovieSystem sys = new BranchMovieSystem(rows, cols, branches, dates, shows);
		
		while (true) {
			printMenu();
			int menu = readInt(sc);
			
			if (menu == 0) {
				System.out.println("프로그램을 종료합니다.");
				break;
			}
			
			if (menu == 1) {
				int[] ctx = selectContext(sc, sys);
				if (ctx != null) sys.showSeats(ctx[0], ctx[1], ctx[2]);
			} else if (menu == 2) {
				int[] ctx = selectContext(sc, sys);
				if (ctx == null) continue;
				
				System.out.print("예매자 이름: ");
				String name = readToken(sc);
				if (name.length() == 0) {
					System.out.println("이름이 비어 있습니다.");
					continue;
				}
				
				System.out.print("예매할 행(1~" + sys.getRows() + "): ");
				int row = readInt(sc);
				System.out.print("예매할 열(1~" + sys.getCols() + "): ");
				int col = readInt(sc);
				
				if (!sys.isValidSeat(row,  col)) {
					System.out.println("좌석 번호가 범위를 벗어났습니다.");
					continue;
				}
				
				boolean ok = sys.reserveSeat(ctx[0], ctx[1], ctx[2],row, col, name);
				if (ok) {
					char g = sys.getGradeAt(row, col);
					int price = sys.getPriceAt(row , col);
					System.out.println("예매 완료: "
							+ sys.getBranchLabel(ctx[0]) + " | "
							+ sys.getDateLabel(ctx[1]) + " | "
							+ sys.getDateLabel(ctx[2]) + " | "
							+ row + "행 " + col + "열 | "
							+ (g == 'P' ? "프리미엄" : "일반") + " | "
							+ price + "원");
				} else {
					String booked = sys.getNameAt(ctx[0], ctx[1], ctx[2], row, col);
					if (booked == null) booked = "알 수 없음";
					System.out.println("이미 에매된 좌석입니다. (에매자: " + booked + ")");
				}
			} else if (menu == 3) {
				int[] ctx = selectContext(sc, sys);
				if (ctx == null) continue;
				
				System.out.print("취소자 이름: ");
				String name = readToken(sc);
				if (name.length() == 0) {
					System.out.println("이름이 버어 있습니다.");
					continue;
				}
				
				System.out.print("취소할 행(1~" + sys.getRows() + "): ");
				int row = readInt(sc);
				System.out.print("취소할 열(1~" + sys.getCols() + "): ");
				int col = readInt(sc);
				
				if (!sys.isValidSeat(row, col)) {
					System.out.println("좌석 번호가 범위를 벗어났습니다.");
					continue;
				}
				
				if (!sys.isReserved(ctx[0], ctx[1], ctx[2], row, col)) {
					System.out.println("예매되지 않은 좌석입니다.");
					continue;
				}
				
				boolean ok = sys.cancelSeat(ctx[0],ctx[1], ctx[2], row, col, name);
				if (ok) {
					System.out.println("취소 완료: "
							+ sys.getBranchLabel(ctx[0]) + " | "
							+ sys.getDateLabel(ctx[1]) + " | "
							+ sys.getShowLabel(ctx[2]) + " | "
							+ row + "행 " + col + "열");
				} else {
					String booked = sys.getNameAt(ctx[0],ctx[1], ctx[2], row, col);
					if (booked == null) booked = "";
					System.out.println("이름이 일치하지 않습니다. (예매자: " + booked + ")");
				}
			} else if (menu == 4) {
				int[] ctx = selectContext(sc, sys);
				if (ctx == null) continue;
				
				int reserved = sys.countReserved(ctx[0], ctx[1], ctx[2]);
				int available = sys.countAvailable(ctx[0], ctx[1], ctx[2]);
				int total = sys.getRows() * sys.getCols();
				int revenue = sys.calcRevenue(ctx[0], ctx[1], ctx[2]);
				
				System.out.println();
				System.out.println("선택 컴텍스트 통계");
				System.out.println("지점: " + sys.getBranchLabel(ctx[0]));
				System.out.println("날짜: " + sys.getDateLabel(ctx[1]));
				System.out.println("회차: " + sys.getShowLabel(ctx[2]));
				System.out.println("전체 좌석 수: " + total);
				System.out.println("예매 좌석 수: " + reserved);
				System.out.println("남은 좌석 수: " + available);
				System.out.println("매출: " + revenue + "원");
				System.out.println();
			} else if (menu == 5) {
				int[] ctx = selectContext(sc, sys);
				if (ctx != null) sys.listReservations(ctx[0],ctx[1], ctx[2]);
			} else if (menu == 6) {
				int b = selectBranch(sc, sys);
				if (b < 0) continue;
				System.out.println("지점 매출: " + sys.getBranchLabel(b) + " | " + sys.calcRevenueByBranch(b) + "원");
			} else if (menu == 7) {
				System.out.println("전체 매출: " + sys.calcRevenueAll() + "원");
			} else {
				System.out.println("잘못된 메뉴 번호입니다.");
			}
		}
		
		sc.close();
	}
}
