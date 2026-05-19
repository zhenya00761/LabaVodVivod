import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class Performance {
  private LocalDate date;
  private LocalTime time;
  private String title;

  public Performance(LocalDate date, LocalTime time, String title) {
    this.date = date;
    this.time = time;
    this.title = title;
  }

  public LocalDate getDate() {
    return date;
  }

  public LocalTime getTime() {
    return time;
  }

  public String getTitle() {
    return title;
  }

  @Override
  public String toString() {
    String dateStr = date.format(DateTimeFormatter.ofPattern("dd.MM.yyyy"));
    String timeStr = time.format(DateTimeFormatter.ofPattern("HH:mm"));
    return dateStr + " в " + timeStr + " - " + title;
  }

  public String toFileString() {
    return String.format("%02d %02d %02d %s %s",
        date.getDayOfMonth(),
        date.getMonthValue(),
        date.getYear() % 100,
        time.format(DateTimeFormatter.ofPattern("HH:mm")),
        title);
  }

  public static Performance fromString(String line) {
    String[] parts = line.split(" ", 5);

    int day = Integer.parseInt(parts[0]);
    int month = Integer.parseInt(parts[1]);
    int year = Integer.parseInt(parts[2]) + 2000;  // 25 -> 2025

    LocalDate date = LocalDate.of(year, month, day);

    String[] timeParts = parts[3].split(":");
    int hours = Integer.parseInt(timeParts[0]);
    int minutes = Integer.parseInt(timeParts[1]);
    LocalTime time = LocalTime.of(hours, minutes);

    String title = parts[4];

    return new Performance(date, time, title);
  }


}