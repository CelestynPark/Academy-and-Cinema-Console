
public class Course {
	private final int id;
	private final String title;
	private final String category;
	private final String level;
	private final int maxSeats;
	
	public Course(int id, String title, String category, String level, int maxSeats) {
		this.id = id;
		this.title = title == null ? "" : title.trim();
		this.category = (category == null || category.trim().length() == 0) ? "일반" : category.trim();
		this.level = (level == null || level.trim().length() == 0) ? "기초" : level.trim();
		this.maxSeats = maxSeats <= 0 ? 10 : maxSeats;
	}
	
	public int getId() {
		return id;
	}
	
	public String getTitle() {
		return title;
	}
	
	public String getCategory() {
		return category;
	}
	
	public String getLevel() {
		return level;
	}
	
	public int getMaxSeats() {
		return maxSeats;
	}
}
