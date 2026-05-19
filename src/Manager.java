import java.io.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Scanner;

public class Manager {

  private ArrayList<Performance> performances;
  private Scanner scanner;
  private static final String FILE_NAME = "afisha.txt";

  public Manager() {
    this.performances = new ArrayList<>();
    this.scanner = new Scanner(System.in);
  }

  public static void main(String[] args) {
    Manager manager = new Manager();
    manager.loadFromFile();
    manager.showMenu();
  }

  public void loadFromFile() {
    File file = new File(FILE_NAME);

    if (!file.exists()) {
      System.out.println("Файл " + FILE_NAME + " не найден. Начинаем с пустой афиши.");
      return;
    }

    try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
      String line;
      int count = 0;

      while ((line = reader.readLine()) != null) {
        if (line.trim().isEmpty()) {
          continue;
        }

        try {
          Performance p = Performance.fromString(line);
          performances.add(p);
          count++;
        } catch (Exception e) {
          System.out.println("Ошибка в строке: " + line);
        }
      }

      System.out.println("Загружено спектаклей: " + count);

    } catch (IOException e) {
      System.out.println("Ошибка при чтении файла: " + e.getMessage());
    }
  }

  public void saveToFile() {
    try (PrintWriter writer = new PrintWriter(new FileWriter(FILE_NAME))) {
      for (Performance p : performances) {
        writer.println(p.toFileString());
      }
      System.out.println("Данные сохранены в " + FILE_NAME);
    } catch (IOException e) {
      System.out.println("Ошибка при сохранении: " + e.getMessage());
    }
  }

  public void showMenu() {
    while (true) {
      System.out.println("\n╔════════════════════════════╗");
      System.out.println("║    ВОЛКОВСКИЙ ТЕАТР        ║");
      System.out.println("╠════════════════════════════╣");
      System.out.println("║ 1. Показать все спектакли  ║");
      System.out.println("║ 2. Добавить спектакль      ║");
      System.out.println("║ 3. Поиск спектакля         ║");
      System.out.println("║ 4. Выход                   ║");
      System.out.println("╚════════════════════════════╝");
      System.out.print("Выберите действие (1-4): ");

      String input = scanner.nextLine();

      switch (input) {
        case "1":
          showAllPerformances();
          break;
        case "2":
          addPerformance();
          break;
        case "3":
          searchMenu();
          break;
        case "4":
          saveToFile();
          System.out.println("До свидания!");
          return;
        default:
          System.out.println("Неверный выбор! Попробуйте еще раз.");
      }
    }
  }

  public void showAllPerformances() {
    if (performances.isEmpty()) {
      System.out.println("\n Афиша пуста.");
      return;
    }

    System.out.println("\nАФИША ВОЛКОВСКОГО ТЕАТРА:");
    System.out.println("===============================");

    for (int i = 0; i < performances.size(); i++) {
      System.out.println((i + 1) + ". " + performances.get(i));
    }
  }


  public void addPerformance() {
    System.out.println("\nДОБАВЛЕНИЕ НОВОГО СПЕКТАКЛЯ");
    System.out.println("──────────────────────────────");

    try {
      System.out.print("Введите день (1-31): ");
      int day = Integer.parseInt(scanner.nextLine());

      System.out.print("Введите месяц (1-12): ");
      int month = Integer.parseInt(scanner.nextLine());

      System.out.print("Введите год (например, 2025): ");
      int year = Integer.parseInt(scanner.nextLine());

      System.out.print("Введите время (например, 19:00): ");
      String timeStr = scanner.nextLine();
      String[] timeParts = timeStr.split(":");
      int hours = Integer.parseInt(timeParts[0]);
      int minutes = Integer.parseInt(timeParts[1]);

      System.out.print("Введите название спектакля: ");
      String title = scanner.nextLine();

      LocalDate date = LocalDate.of(year, month, day);
      LocalTime time = LocalTime.of(hours, minutes);
      Performance newPerformance = new Performance(date, time, title);


      performances.add(newPerformance);
      saveToFile();

      System.out.println("\nСпектакль успешно добавлен!");
      System.out.println("   " + newPerformance);

    } catch (Exception e) {
      System.out.println("\nОшибка при вводе данных!");
      System.out.println("   Проверьте правильность ввода.");
      System.out.println("   Ошибка: " + e.getMessage());
    }
  }

  public void searchMenu() {
    System.out.println("\nПОИСК СПЕКТАКЛЕЙ");
    System.out.println("──────────────────");
    System.out.println("1. Поиск по названию");
    System.out.println("2. Поиск по дате");
    System.out.print("Выберите тип поиска (1-2): ");

    String input = scanner.nextLine();

    switch (input) {
      case "1":
        searchByTitle();
        break;
      case "2":
        searchByDate();
        break;
      default:
        System.out.println("Неверный выбор!");
    }
  }

  public void searchByTitle() {
    System.out.print("\nВведите название (или часть названия): ");
    String searchTitle = scanner.nextLine().toLowerCase();

    ArrayList<Performance> results = new ArrayList<>();

    for (Performance p : performances) {
      if (p.getTitle().toLowerCase().contains(searchTitle)) {
        results.add(p);
      }
    }

    if (results.isEmpty()) {
      System.out.println("\nСпектакли не найдены!");
      return;
    }

    String criteria = "Поиск по названию: " + searchTitle;
    showSearchResults(criteria, results);
    saveSearchResults(criteria, results);
  }

  public void searchByDate() {
    try {
      System.out.print("\nВведите день (1-31): ");
      int day = Integer.parseInt(scanner.nextLine());

      System.out.print("Введите месяц (1-12): ");
      int month = Integer.parseInt(scanner.nextLine());

      System.out.print("Введите год (например, 2025): ");
      int year = Integer.parseInt(scanner.nextLine());

      LocalDate searchDate = LocalDate.of(year, month, day);

      ArrayList<Performance> results = new ArrayList<>();

      for (Performance p : performances) {
        if (p.getDate().equals(searchDate)) {
          results.add(p);
        }
      }

      if (results.isEmpty()) {
        System.out.println("\nСпектакли на эту дату не найдены!");
        return;
      }

      String criteria = "Поиск по дате: " +
          searchDate.format(java.time.format.DateTimeFormatter.ofPattern("dd.MM.yyyy"));
      showSearchResults(criteria, results);
      saveSearchResults(criteria, results);

    } catch (Exception e) {
      System.out.println("\nОшибка при вводе даты!");
      System.out.println("   Проверьте правильность ввода.");
    }
  }
  public void showSearchResults(String criteria, ArrayList<Performance> results) {
    System.out.println("\nРЕЗУЛЬТАТЫ ПОИСКА");
    System.out.println("====================");
    System.out.println(criteria);
    System.out.println("Найдено спектаклей: " + results.size());
    System.out.println("--------------------");

    java.util.TreeSet<String> titles = new java.util.TreeSet<>();
    for (Performance p : results) {
      titles.add(p.getTitle());
    }

    for (String title : titles) {
      System.out.println("\n" + title + ":");
      for (Performance p : results) {
        if (p.getTitle().equals(title)) {
          System.out.println("   " +
              p.getDate().format(java.time.format.DateTimeFormatter.ofPattern("dd.MM.yyyy")) +
              " в " +
              p.getTime().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm")));
        }
      }
    }
  }

  public void saveSearchResults(String criteria, ArrayList<Performance> results) {
    try (PrintWriter writer = new PrintWriter(new FileWriter("search_results.txt"))) {
      writer.println(criteria);
      writer.println();

      java.util.TreeSet<String> titles = new java.util.TreeSet<>();
      for (Performance p : results) {
        titles.add(p.getTitle());
      }

      for (String title : titles) {
        writer.println(title);
        for (Performance p : results) {
          if (p.getTitle().equals(title)) {
            writer.println(
                p.getDate().format(java.time.format.DateTimeFormatter.ofPattern("dd.MM.yyyy")) +
                    " в " +
                    p.getTime().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm"))
            );
          }
        }
        writer.println();
      }

      System.out.println("\nРезультаты сохранены в файл: search_results.txt");

    } catch (IOException e) {
      System.out.println("Ошибка при сохранении результатов: " + e.getMessage());
    }
  }

}
