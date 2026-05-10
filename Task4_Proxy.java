import java.io.*;
import java.nio.file.*;
import java.util.*;

// Інтерфейс читача
interface TextReader {
    char[][] readFile(String filename);
}

// Реальний читач файлів
class SmartTextReader implements TextReader {
    @Override
    public char[][] readFile(String filename) {
        List<char[]> lines = new ArrayList<>();
        
        try {
            List<String> allLines = Files.readAllLines(Paths.get(filename));
            for (String line : allLines) {
                lines.add(line.toCharArray());
            }
        } catch (IOException e) {
            System.err.println("Помилка читання файлу: " + e.getMessage());
            return new char[0][0];
        }
        
        return lines.toArray(new char[0][0]);
    }
}

// Проксі з логуванням
class SmartTextChecker implements TextReader {
    private SmartTextReader reader;
    
    public SmartTextChecker() {
        this.reader = new SmartTextReader();
    }
    
    @Override
    public char[][] readFile(String filename) {
        System.out.println("📂 Відкриття файлу: " + filename);
        
        char[][] result = reader.readFile(filename);
        
        int totalLines = result.length;
        int totalChars = 0;
        for (char[] line : result) {
            totalChars += line.length;
        }
        
        System.out.println("📖 Прочитано рядків: " + totalLines);
        System.out.println("📝 Прочитано символів: " + totalChars);
        System.out.println("🔒 Файл закрито: " + filename);
        
        return result;
    }
}

// Проксі з обмеженням доступу
class SmartTextReaderLocker implements TextReader {
    private SmartTextReader reader;
    private String regex;
    
    public SmartTextReaderLocker(String regex) {
        this.reader = new SmartTextReader();
        this.regex = regex;
    }
    
    @Override
    public char[][] readFile(String filename) {
        if (filename.matches(regex)) {
            System.out.println("🚫 Access denied! Файл '" + filename + "' заборонено для читання.");
            return new char[0][0];
        }
        
        System.out.println("✅ Доступ дозволено до файлу: " + filename);
        return reader.readFile(filename);
    }
}

// Демонстрація
public class Task4_Proxy {
    public static void main(String[] args) {
        System.out.println("=== Завдання 4: Проксі ===\n");
        
        // Створення тестового файлу
        try {
            Files.write(Paths.get("test.txt"), 
                Arrays.asList("Hello World!", "This is a test file.", "Proxy pattern example."));
            Files.write(Paths.get("secret.txt"), 
                Arrays.asList("SECRET DATA", "Password: 12345", "Confidential"));
        } catch (IOException e) {
            e.printStackTrace();
        }
        
        // 1. Звичайний читач
        System.out.println("--- Звичайний SmartTextReader ---");
        TextReader simpleReader = new SmartTextReader();
        char[][] data = simpleReader.readFile("test.txt");
        System.out.println("Розмір масиву: " + data.length + "x" + (data.length > 0 ? data[0].length : 0));
        
        // 2. Читач з логуванням (Proxy)
        System.out.println("\n--- SmartTextChecker (з логуванням) ---");
        TextReader checker = new SmartTextChecker();
        checker.readFile("test.txt");
        
        // 3. Читач з обмеженням доступу
        System.out.println("\n--- SmartTextReaderLocker (з обмеженням) ---");
        TextReader locker = new SmartTextReaderLocker(".*secret.*");
        
        System.out.println("\nСпроба прочитати test.txt:");
        locker.readFile("test.txt");
        
        System.out.println("\nСпроба прочитати secret.txt:");
        locker.readFile("secret.txt");
    }
}