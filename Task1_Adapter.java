import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;

// ========== 1. Клас Logger ==========
class Logger {
    private static final String RESET = "\u001B[0m";
    private static final String GREEN = "\u001B[32m";
    private static final String RED = "\u001B[31m";
    private static final String YELLOW = "\u001B[33m";
    
    public void Log(String message) {
        System.out.println(GREEN + "[LOG] " + message + RESET);
    }
    
    public void Error(String message) {
        System.out.println(RED + "[ERROR] " + message + RESET);
    }
    
    public void Warn(String message) {
        System.out.println(YELLOW + "[WARN] " + message + RESET);
    }
}

// ========== 2. Клас для запису у файл ==========
class SimpleFileWriter {
    private String filename;
    
    public SimpleFileWriter(String filename) {
        this.filename = filename;
    }
    
    public void Write(String text) {
        try {
            FileWriter writer = new FileWriter(filename, true);
            writer.write(text);
            writer.close();
        } catch (IOException e) {
            System.out.println("Помилка запису: " + e.getMessage());
        }
    }
    
    public void WriteLine(String text) {
        Write(text + "\n");
    }
}

// ========== 3. Адаптер ==========
class FileLoggerAdapter extends Logger {
    private SimpleFileWriter fileWriter;
    
    public FileLoggerAdapter(String filename) {
        this.fileWriter = new SimpleFileWriter(filename);
    }
    
    @Override
    public void Log(String message) {
        String timestamp = LocalDateTime.now().toString();
        fileWriter.WriteLine(timestamp + " [LOG] " + message);
        super.Log(message);
    }
    
    @Override
    public void Error(String message) {
        String timestamp = LocalDateTime.now().toString();
        fileWriter.WriteLine(timestamp + " [ERROR] " + message);
        super.Error(message);
    }
    
    @Override
    public void Warn(String message) {
        String timestamp = LocalDateTime.now().toString();
        fileWriter.WriteLine(timestamp + " [WARN] " + message);
        super.Warn(message);
    }
}

// ========== 4. Запуск ==========
public class Task1_Adapter {
    public static void main(String[] args) {
        System.out.println("=== ЗАВДАННЯ 1: Адаптер ===\n");
        
        // Звичайний логер
        Logger logger = new Logger();
        logger.Log("Програма запущена");
        logger.Warn("Увага! Низький рівень батареї");
        logger.Error("Помилка з'єднання");
        
        System.out.println("\n--- Файловий логер (через адаптер) ---\n");
        
        // Файловий логер
        FileLoggerAdapter fileLogger = new FileLoggerAdapter("app.log");
        fileLogger.Log("Користувач увійшов в систему");
        fileLogger.Warn("Спроба доступу до закритого файлу");
        fileLogger.Error("Не вдалося зберегти зміни");
        
        System.out.println("\n✅ Перевірте файл 'app.log' - там також є записи!");
    }
}