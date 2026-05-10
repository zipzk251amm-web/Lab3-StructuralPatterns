import java.util.*;
import java.io.*;

// Фабрика легковаговиків для CSS класів
class CSSClassFactory {
    private static Map<String, List<String>> classCache = new HashMap<>();
    
    public static List<String> getClass(String className) {
        return classCache.computeIfAbsent(className, k -> {
            List<String> classes = new ArrayList<>();
            classes.add(className);
            return classes;
        });
    }
    
    public static int getCacheSize() {
        return classCache.size();
    }
}

// Легковаговик для тегів
class TagFlyweight {
    private String tagName;
    private DisplayType displayType;
    private ClosingType closingType;
    
    public TagFlyweight(String tagName, DisplayType displayType, ClosingType closingType) {
        this.tagName = tagName;
        this.displayType = displayType;
        this.closingType = closingType;
    }
    
    public String getTagName() { return tagName; }
    public DisplayType getDisplayType() { return displayType; }
    public ClosingType getClosingType() { return closingType; }
}

// Фабрика тегів
class TagFlyweightFactory {
    private static Map<String, TagFlyweight> tagCache = new HashMap<>();
    
    public static TagFlyweight getTag(String tagName, DisplayType displayType, ClosingType closingType) {
        String key = tagName + ":" + displayType + ":" + closingType;
        return tagCache.computeIfAbsent(key, k -> new TagFlyweight(tagName, displayType, closingType));
    }
    
    public static int getCacheSize() {
        return tagCache.size();
    }
}

// Оптимізований LightElementNode з використанням легковаговиків
class LightElementNodeFlyweight extends LightNode {
    private TagFlyweight tagFlyweight;
    private List<String> cssClasses;
    private List<LightNode> children;
    
    public LightElementNodeFlyweight(String tagName, DisplayType displayType, ClosingType closingType) {
        this.tagFlyweight = TagFlyweightFactory.getTag(tagName, displayType, closingType);
        this.cssClasses = new ArrayList<>();
        this.children = new ArrayList<>();
    }
    
    public void addClass(String className) {
        cssClasses.addAll(CSSClassFactory.getClass(className));
    }
    
    public void addChild(LightNode child) {
        children.add(child);
    }
    
    private String getClassString() {
        if (cssClasses.isEmpty()) return "";
        return " class=\"" + String.join(" ", cssClasses) + "\"";
    }
    
    @Override
    public String render() {
        StringBuilder sb = new StringBuilder();
        sb.append("<").append(tagFlyweight.getTagName()).append(getClassString());
        
        if (tagFlyweight.getClosingType() == ClosingType.SINGLE) {
            sb.append("/>");
        } else {
            sb.append(">");
            for (LightNode child : children) {
                sb.append(child.render());
            }
            sb.append("</").append(tagFlyweight.getTagName()).append(">");
        }
        
        return sb.toString();
    }
    
    @Override
    public String renderInner() {
        if (tagFlyweight.getClosingType() == ClosingType.SINGLE) return "";
        StringBuilder sb = new StringBuilder();
        for (LightNode child : children) {
            sb.append(child.render());
        }
        return sb.toString();
    }
}

// Парсер книги в HTML
class BookToHTMLConverter {
    private String bookText;
    private List<LightNode> nodes;
    
    public BookToHTMLConverter(String bookText) {
        this.bookText = bookText;
        this.nodes = new ArrayList<>();
    }
    
    public void convert() {
        String[] lines = bookText.split("\\r?\\n");
        
        for (int i = 0; i < lines.length; i++) {
            String line = lines[i];
            
            if (i == 0) {
                // Перший рядок = <h1>
                LightElementNodeFlyweight h1 = new LightElementNodeFlyweight("h1", DisplayType.BLOCK, ClosingType.PAIRED);
                h1.addChild(new LightTextNode(line));
                nodes.add(h1);
            }
            else if (line.length() < 20) {
                // Рядок менше 20 символів = <h2>
                LightElementNodeFlyweight h2 = new LightElementNodeFlyweight("h2", DisplayType.BLOCK, ClosingType.PAIRED);
                h2.addChild(new LightTextNode(line));
                nodes.add(h2);
            }
            else if (line.startsWith(" ") || line.startsWith("\t")) {
                // Починається з пробілу = <blockquote>
                LightElementNodeFlyweight blockquote = new LightElementNodeFlyweight("blockquote", DisplayType.BLOCK, ClosingType.PAIRED);
                blockquote.addChild(new LightTextNode(line.trim()));
                nodes.add(blockquote);
            }
            else {
                // Звичайний рядок = <p>
                LightElementNodeFlyweight p = new LightElementNodeFlyweight("p", DisplayType.BLOCK, ClosingType.PAIRED);
                p.addChild(new LightTextNode(line));
                nodes.add(p);
            }
        }
    }
    
    public String render() {
        StringBuilder sb = new StringBuilder();
        sb.append("<!DOCTYPE html>\n<html>\n<head>\n<title>Book</title>\n</head>\n<body>\n");
        for (LightNode node : nodes) {
            sb.append(node.render()).append("\n");
        }
        sb.append("</body>\n</html>");
        return sb.toString();
    }
    
    public void printMemoryStats() {
        Runtime runtime = Runtime.getRuntime();
        System.out.println("Використання пам'яті:");
        System.out.println("  - TagFlyweightFactory кеш: " + TagFlyweightFactory.getCacheSize() + " унікальних тегів");
        System.out.println("  - CSSClassFactory кеш: " + CSSClassFactory.getCacheSize() + " унікальних класів");
        System.out.println("  - Кількість вузлів: " + nodes.size());
        System.out.println("  - Загальна пам'ять: " + runtime.totalMemory() / 1024 + " KB");
        System.out.println("  - Вільна пам'ять: " + runtime.freeMemory() / 1024 + " KB");
    }
}

// Демонстрація
public class Task6_Flyweight {
    public static void main(String[] args) {
        System.out.println("=== Завдання 6: Легковаговик (Flyweight) ===\n");
        
        // Текст книги
        String bookText = 
            "Вступ до програмування\n" +
            "Це дуже довгий текст, який містить більше двадцяти символів тому він буде звичайним параграфом.\n" +
            "  Цитата з відступом\n" +
            "Короткий текст\n" +
            "Ще один звичайний параграф з великою кількістю слів і символів для демонстрації.\n" +
            "  Ще одна цитата\n" +
            "Висновки\n" +
            "Фінальний параграф з підсумками всієї роботи та результатами виконання завдання.\n";
        
        System.out.println("--- Конвертація книги в HTML ---");
        BookToHTMLConverter converter = new BookToHTMLConverter(bookText);
        converter.convert();
        
        System.out.println("\n--- Результат HTML ---");
        System.out.println(converter.render());
        
        System.out.println("\n--- Статистика пам'яті з використанням Легковаговика ---");
        converter.printMemoryStats();
        
        // Порівняння зі звичайним підходом
        System.out.println("\n--- Порівняння ---");
        System.out.println("Без використання Flyweight кожен тег та клас створювався б окремо.");
        System.out.println("Завдяки Flyweight ми перевикористовуємо однакові теги та CSS класи.");
    }
}