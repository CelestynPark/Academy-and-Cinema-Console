public class BranchMovieSystem {
	private final int rows;
	private final int cols;
	
	private final String[] branches;
	private final String[] dates;
	private final String[] showtimes;
	
	private final int branchCount;
	private final int dateCount;
	private final int showCount;
	
	private final char[][] grade;
	
	private final boolean[][][][][] reserved;
	private final String[][][][][] names;
	
	private static final int PRICE_NORMAL = 12000;
	private static final int PRICE_PREMIUM = 18000;
	
	public BranchMovieSystem(int rows, int cols, String[] branches, String[] dates, String[] showtimes) {
		this.rows = rows <= 0 ? 5 : rows;
		this.cols = cols <= 0 ? 5 : cols;
		
		this.branches = (branches == null || branches.length == 0) ? new String[] {"본점"} : branches;
		this.dates = (dates == null || dates.length == 0) ? new String[] {"오늘"} : dates;
		this.showtimes = (showtimes == null || showtimes.length == 0) ? new String[] {"1회차", "2회차", "3회차"} : showtimes;
		
		this.branchCount = this.branches.length;
		this.dateCount = this.dates.length;
		this.showCount = this.showtimes.length;
		
		this.grade = new char[this.rows][this.cols];
		initGrades();
		
		this.reserved = new boolean[branchCount][dateCount][showCount][this.rows][this.cols];
		this.names = new String[branchCount][dateCount][showCount][this.rows][this.cols];
	}
	
	private void initGrades() {
		int premiumRows = calcPremiumRows();
		for (int r = 0; r < rows; r++) {
			for (int c = 0; c < cols; c++) {
				grade[r][c] = (r >= rows - premiumRows) ? 'P' : 'N';
			}
		}
	}
	
	private int calcPremiumRows() {
		if (rows >= 8) return 3;
		if (rows >= 5) return 2;
		return 1;
	}
	
	public int getRows() {
		return rows;
	}
	
	public int getCols() {
		return cols;
	}
	
	public int getBranchCount() {
		return branchCount;
	}
	
	public int getDateCount() {
		return dateCount;
	}
	
	public int getShowCount() {
		return showCount;
	}
	
	public boolean isValidBranch(int b) {
		return b >= 0 && b < branchCount;
	}
	
	public boolean isValidDate(int d) {
		return d >= 0 && d < dateCount;
	}
	
	public boolean isValidShow(int s) {
		return s >= 0 && s < showCount;
	}
	
	public boolean isValidSeat(int row, int col) {
		return row >= 1 && row <= rows && col >= 1 && col <= cols;
	}
	
	public String getBranchLabel(int b) {
		return isValidBranch(b) ? branches[b] : "";
	}
	
	public String getDateLabel(int d) {
		return isValidDate(d) ? dates[d] : "";
	}
	
	public String getShowLabel(int s) {
		return isValidShow(s) ? showtimes[s] : "";
	}
	
	public char getGradeAt(int row, int col) {
		if (!isValidSeat(row, col)) return 'N';
		return grade[row - 1][col - 1];
	}
	
	public int getPriceAt(int row, int col) {
		return getGradeAt(row, col) == 'P' ? PRICE_PREMIUM : PRICE_NORMAL;
	}
	
	public boolean isReserved(int b, int d, int s, int row, int col) {
		if (!isValidBranch(b) || !isValidDate(d) || !isValidShow(s)) return false;
		if (!isValidSeat(row, col)) return false;
		return reserved[b][d][s][row - 1][col - 1];
	}
	
	public String getNameAt(int b, int d, int s, int row, int col) {
		if (!isValidBranch(b) || !isValidDate(d) || isValidShow(s)) return null;
		if (!isValidSeat(row, col)) return null;
		return names[b][d][s][row - 1][col - 1];
	}
	
	public boolean reserveSeat(int b, int d, int s, int row, int col, String name) {
		if (!isValidBranch(b) || !isValidDate(d) || !isValidShow(s)) return false;
		if (!isValidSeat(row, col)) return false;
		
		int r = row - 1;
		int c = col - 1;
		
		if (reserved[b][d][s][r][c]) return false;
		
		reserved[b][d][s][r][c] = true;
		names[b][d][s][r][c] = name;
		return true;
	}
	
	public boolean cancelSeat(int b, int d, int s, int row, int col, String name) {
		if (!isValidBranch(b) || !isValidDate(d) || !isValidShow(s)) return false;
		if (!isValidSeat(row, col)) return false;
		
		int r = row - 1;
		int c = col - 1;
		
		if (!reserved[b][d][s][r][c]) return false;
		
		String booked = names[b][d][s][r][c];
		if (booked == null) booked = "";
		
		if (!booked.equals(name == null ? "" : name)) return false;
		
		reserved[b][d][s][r][c] = false;
		names[b][d][s][r][c] = null;
		return true;
	}
	
	public void showSeats(int b, int d, int s) {
		if (!isValidBranch(b) || !isValidDate(d) || !isValidShow(s)) return;
		
		System.out.println();
		System.out.println("지점: " + getBranchLabel(b) + " | 날짜: " + getDateLabel(d) + " | 회차: " + getShowLabel(s));
		System.out.println("표기: 0=일반 빈좌석, P=프리미엄 변좌석, X=예매좌석");
		
		System.out.print("    ");
		for (int c = 1; c <= cols; c++) System.out.printf("%3d", c);
		System.out.println();
		
		System.out.print("    ");
		for (int c = 0; c < cols; c++) System.out.print("---");
		System.out.println();
		
		for (int r = 0; r < rows; r++) {
			System.out.printf("%3d|", r + 1);
			for (int c = 0; c < cols; c++) {
				if (reserved[b][d][s][r][c]) {
					System.out.print("  X");
				} else {
					System.out.print(grade[r][c] == 'P' ? " P" : " 0");
				}
			}
			System.out.println();
		}
		System.out.println();
	}
	
	public int countReserved(int b, int d, int s) {
		if (!isValidBranch(b) || !isValidDate(d) || !isValidShow(s)) return 0;
		int count = 0;
		for (int r = 1; r <= rows; r++) {
			for(int c = 1; c <= cols; c++) {
				if (isReserved(b, d, s, r, c)) count++;
			}
		}
		return count;
	}
	
	public int countAvailable(int b, int d, int s) {
		return rows * cols - countReserved(b, d, s);
	}
	
	public int calcRevenue(int b, int d, int s) {
		if (!isValidBranch(b) || !isValidDate(d) || !isValidShow(s)) return 0;
		int sum = 0;
		for (int r = 1; r <= rows; r++) {
			for (int c = 1; c <= cols; c++) {
				if (isReserved(b, d, s, r, c)) sum += getPriceAt(r, c);
			}
		}
		return sum;
	}
	
	public int calcRevenueByBranch(int b) {
		if (!isValidBranch(b)) return 0;
		int sum = 0;
		for (int d = 0; d < dateCount; d++) {
			for (int s = 0; s < showCount; s++) {
				sum += calcRevenue(b, d, s);
			}
		}
		return sum;
	}
	
	public int calcRevenueAll() {
		int sum = 0;
		for (int b = 0; b < branchCount; b++) sum += calcRevenueByBranch(b);
		return sum;
	}
	
	public void listReservations(int b, int d, int s) {
		if (!isValidBranch(b) || !isValidDate(d) || !isValidShow(s)) return;
		
		System.out.println();
		System.out.println("예매 내역");
		System.out.println("지점: " + getBranchLabel(b) + " | 날짜: " + getDateLabel(b) + " | 회차: " + getShowLabel(s));
		
		int printed = 0;
		for (int r = 1; r <= rows; r++) {
			for (int c = 1; c <= cols; c++) {
				if (isReserved(b, d, s, r, c)) {
					String name = getNameAt(b, d, s, r, c);
					char g = getGradeAt(r, c);
					int price = getPriceAt(r, c);
					
					System.out.println(
							r + "행 " + c + "열"
							  + " | " + (g == 'P' ? "프리미엄" : "일반")
							  + " | "  + price + "원"
							  + " | 예매자: " + (name == null ? "" : name)
					);
					printed++;
				}
			} 
		}
		
		if (printed == 0) System.out.println("예매 내역이 업습니다.");
		
		System.out.println("--------------------------------");
		System.out.println();
	}
}
