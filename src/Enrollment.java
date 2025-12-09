
public class Enrollment {
	private final int studentId;
	private final int courseId;
	private boolean active;
	private boolean hasScore;
	private int score;
	
	public Enrollment(int studentId, int courseId) {
		this.studentId = studentId;
		this.courseId = courseId;
		this.active = true;
		this.hasScore = false;
		this.score = 0;
	}
	
	public int getStudentId() {
		return studentId;
	}
	
	public int getCourseId() {
		return courseId;
	}
	
	public boolean isActive() {
		return active;
	}
	
	public boolean hasScore() {
		return hasScore;
	}
	
	public int getScore() {
		return score;
	}
	
	public void activate() {
		this.active = true;
	}
	
	public void deactivate() {
		this.active = false;
	}
	
	public boolean setScore(int score) {
		if (score < 0 || score > 100) return false;
		this.score = score;
		this.hasScore = true;
		return true;
	}
}
