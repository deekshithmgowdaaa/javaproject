import java.io.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/*
 * FitTrack - simple student fitness tracker.
 * Everything is in this one file.
 * Parts: 1) exception  2) interface  3) Food and Workout  4) Person and Student  5) main program
 */

// ---------------------------------------------------------------
// 1) EXCEPTION HANDLING: our own error, used when the user types wrong data
// ---------------------------------------------------------------
class InvalidInputException extends Exception {
    InvalidInputException(String message) {
        super(message);
    }
}

// ---------------------------------------------------------------
// 2) INTERFACE (abstraction): anything we can log must have these two methods
// ---------------------------------------------------------------
interface Trackable extends Serializable {
    String describe();     // text to show on screen

    double calories();     // food = plus, workout = minus
}

// ---------------------------------------------------------------
// 3) Food and Workout both IMPLEMENT the interface
// ---------------------------------------------------------------
class Food implements Trackable {
    private String name;
    private double kcal;

    Food(String name, double kcal) throws InvalidInputException {
        if (kcal <= 0 || kcal > 3000) {
            throw new InvalidInputException("Calories must be between 1 and 3000.");
        }
        this.name = name;
        this.kcal = kcal;
    }

    public String describe() {
        return "Food: " + name + " (" + kcal + " kcal eaten)";
    }

    public double calories() {
        return kcal;                 // eating adds calories
    }
}

class Workout implements Trackable {
    private String name;
    private int minutes;

    Workout(String name, int minutes) throws InvalidInputException {
        if (minutes <= 0 || minutes > 300) {
            throw new InvalidInputException("Minutes must be between 1 and 300.");
        }
        this.name = name;
        this.minutes = minutes;
    }

    public String describe() {
        return "Workout: " + name + " (" + minutes + " min, " + minutes * 6 + " kcal burned)";
    }

    public double calories() {
        return -(minutes * 6);       // exercise removes calories (about 6 kcal per minute)
    }
}

// ---------------------------------------------------------------
// 4) ABSTRACT CLASS + INHERITANCE + ENCAPSULATION
// ---------------------------------------------------------------
abstract class Person implements Serializable {
    private String name;             // private = ENCAPSULATION
    private int age;

    Person(String name, int age) throws InvalidInputException {
        if (age < 10 || age > 100) {
            throw new InvalidInputException("Age must be between 10 and 100.");
        }
        this.name = name;
        this.age = age;
    }

    String getName() {
        return name;
    }

    abstract String role();          // every child class must write this
}

class Student extends Person {       // INHERITANCE: Student gets name and age from Person
    private double heightCm;
    private double weightKg;
    private int waterMl;
    private String date = LocalDate.now().toString();
    private List<Trackable> log = new ArrayList<>();   // foods and workouts together

    Student(String name, int age, double heightCm, double weightKg) throws InvalidInputException {
        super(name, age);
        if (heightCm < 100 || heightCm > 250 || weightKg < 25 || weightKg > 300) {
            throw new InvalidInputException("Height must be 100-250 cm and weight 25-300 kg.");
        }
        this.heightCm = heightCm;
        this.weightKg = weightKg;
    }

    String role() {
        return "Student";
    }

    void add(Trackable t) {
        log.add(t);
    }

    void addWater(int ml) throws InvalidInputException {
        if (ml <= 0 || ml > 3000) {
            throw new InvalidInputException("Water must be between 1 and 3000 ml.");
        }
        waterMl += ml;
    }
// 5th person
    //   POLYMORPHISM: same call t.calories(), but Food and Workout each give their own answer
    double netCalories() {
        double sum = 0;
        for (Trackable t : log) {
            sum += t.calories();
        }
        return sum;
    }

    List<Trackable> getLog() {
        return log;
    }

    int getWaterMl() {
        return waterMl;
    }

    double calorieTarget() {
        return weightKg * 30;
    }

    int waterTarget() {
        return (int) (weightKg * 35);
    }

    double bmi() {
        double m = heightCm / 100;
        return weightKg / (m * m);
    }

    String bmiCategory() {
        double b = bmi();
        if (b < 18.5) return "Underweight";
        if (b < 25) return "Normal";
        if (b < 30) return "Overweight";
        return "Obese";
    }

    // The log is for one day only: on a new day it starts empty again
    void startNewDayIfNeeded() {
        String today = LocalDate.now().toString();
        if (!date.equals(today)) {
            date = today;
            log.clear();
            waterMl = 0;
        }
    }
}

// ---------------------------------------------------------------
// 5) MAIN PROGRAM: menu, input and saving
// ---------------------------------------------------------------
public class FitTrack {
    static Scanner sc = new Scanner(System.in);
    static final String FILE = "student_new.dat";

    public static void main(String[] args) {
        Student s = load();
        if (s == null) {
            s = createStudent();
            save(s);
        }
        s.startNewDayIfNeeded();
        System.out.println("Welcome, " + s.getName() + " (" + s.role() + ")");

        while (true) {
            System.out.println("\n1. Today's summary");
            System.out.println("2. Add food");
            System.out.println("3. Add workout");
            System.out.println("4. Add water");
            System.out.println("5. BMI and diet tip");
            System.out.println("0. Exit");
            int choice = (int) number("Choose: ");

            try {
                if (choice == 1) {
                    summary(s);
                } else if (choice == 2) {
                    s.add(new Food(text("Food name: "), number("Calories (kcal): ")));
                } else if (choice == 3) {
                    s.add(new Workout(text("Workout name: "), (int) number("Minutes: ")));
                } else if (choice == 4) {
                    s.addWater((int) number("Water (ml): "));
                } else if (choice == 5) {
                    bmiAndTip(s);
                } else if (choice == 0) {
                    save(s);
                    System.out.println("Bye!");
                    return;
                } else {
                    System.out.println("Invalid choice.");
                }
            } catch (InvalidInputException e) {          // wrong data is caught here
                System.out.println("Error: " + e.getMessage());
            }
            save(s);                                     // save after every action
        }
    }

    static Student createStudent() {
        System.out.println("First time? Enter your details.");
        while (true) {
            try {
                String name = text("Name: ");
                int age = (int) number("Age: ");
                double height = number("Height (cm): ");
                double weight = number("Weight (kg): ");
                return new Student(name, age, height, weight);
            } catch (InvalidInputException e) {
                System.out.println("Error: " + e.getMessage() + " Try again.");
            }
        }
    }

    static void summary(Student s) {
        System.out.println("\n--- Today ---");
        for (Trackable t : s.getLog()) {
            System.out.println(t.describe());
        }
        System.out.printf("Net calories: %.0f / %.0f kcal%n", s.netCalories(), s.calorieTarget());
        System.out.println("Water: " + s.getWaterMl() + " / " + s.waterTarget() + " ml");
    }

    static void bmiAndTip(Student s) {
        System.out.printf("BMI: %.1f (%s)%n", s.bmi(), s.bmiCategory());
        String category = s.bmiCategory();
        if (category.equals("Underweight")) {
            System.out.println("Tip: eat more - banana with milk, peanuts, rice with dal, eggs.");
        } else if (category.equals("Normal")) {
            System.out.println("Tip: keep it balanced - idli, chapati with dal, sprouts, curd.");
        } else {
            System.out.println("Tip: eat lighter - oats, sprouts, roasted chana, buttermilk. Avoid fried food.");
        }
    }

    // ----- reading input safely -----
    static String text(String prompt) {
        while (true) {
            System.out.print(prompt);
            String t = sc.nextLine().trim();
            if (!t.isEmpty()) {
                return t;
            }
            System.out.println("Cannot be empty.");
        }
    }

    static double number(String prompt) {
        while (true) {
            try {
                return Double.parseDouble(text(prompt));
            } catch (NumberFormatException e) {      // user typed letters
                System.out.println("Please enter a number.");
            }
        }
    }

    // ----- saving and loading (serialization) -----
    static void save(Student s) {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(FILE))) {
            out.writeObject(s);
        } catch (IOException e) {
            System.out.println("Could not save: " + e.getMessage());
        }
    }

    static Student load() {
        File f = new File(FILE);
        if (!f.exists()) {
            return null;
        }
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(f))) {
            return (Student) in.readObject();
        } catch (IOException | ClassNotFoundException e) {
            return null;
        }
    }
}
