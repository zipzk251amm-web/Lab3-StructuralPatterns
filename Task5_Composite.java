import java.util.*;

// Абстрактний клас LightNode
abstract class LightNode {
    public abstract String render();
    public abstract String renderInner();
}

// Текстовий вузол
class LightTextNode extends LightNode {
    private String text;
    
    public LightTextNode(String text) {
        this.text = text;
    }
    
    @Override
    public String render() {
        return text;
    }
    
    @Override
    public String renderInner() {
        return text;
    }
    
    public void setText(String text) {
        this.text = text;
    }
    
    public String getText() {
        return text;
    }
}

// Типи відображення
enum DisplayType {
    BLOCK, INLINE
}

// Типи закриття
enum ClosingType {
    SINGLE, PAIRED
}

// Елемент HTML вузла
class LightElementNode extends LightNode {
    private String tagName;
    private DisplayType displayType;
    private ClosingType closingType;
    private List<String> cssClasses;
    private List<LightNode> children;
    
    public LightElementNode(String tagName, DisplayType displayType, ClosingType closingType) {
        this.tagName = tagName;
        this.displayType = displayType;
        this.closingType = closingType;
        this.cssClasses = new ArrayList<>();
        this.children = new ArrayList<>();
    }
    
    public void addClass(String className) {
        cssClasses.add(className);
    }
    
    public void removeClass(String className) {
        cssClasses.remove(className);
    }
    
    public void addChild(LightNode child) {
        children.add(child);
    }
    
    public void removeChild(LightNode child) {
        children.remove(child);
    }
    
    public List<LightNode> getChildren() {
        return children;
    }
    
    public int getChildCount() {
        return children.size();
    }
    
    private String getClassString() {
        if (cssClasses.isEmpty()) return "";
        return " class=\"" + String.join(" ", cssClasses) + "\"";
    }
    
    @Override
    public String render() {
        StringBuilder sb = new StringBuilder();
        sb.append("<").append(tagName).append(getClassString());
        
        if (closingType == ClosingType.SINGLE) {
            sb.append("/>");
        } else {
            sb.append(">");
            for (LightNode child : children) {
                sb.append(child.render());
            }
            sb.append("</").append(tagName).append(">");
        }
        
        return sb.toString();
    }
    
    @Override
    public String renderInner() {
        if (closingType == ClosingType.SINGLE) return "";
        StringBuilder sb = new StringBuilder();
        for (LightNode child : children) {
            sb.append(child.render());
        }
        return sb.toString();
    }
}

// Демонстрація
public class Task5_Composite {
    public static void main(String[] args) {
        System.out.println("=== Завдання 5: Компонувальник (Composite) ===\n");
        
        // Створення HTML таблиці
        LightElementNode table = new LightElementNode("table", DisplayType.BLOCK, ClosingType.PAIRED);
        table.addClass("table");
        table.addClass("table-bordered");
        
        // Створення заголовка таблиці
        LightElementNode thead = new LightElementNode("thead", DisplayType.BLOCK, ClosingType.PAIRED);
        LightElementNode headerRow = new LightElementNode("tr", DisplayType.BLOCK, ClosingType.PAIRED);
        
        String[] headers = {"Ім'я", "Вік", "Місто"};
        for (String header : headers) {
            LightElementNode th = new LightElementNode("th", DisplayType.BLOCK, ClosingType.PAIRED);
            th.addChild(new LightTextNode(header));
            headerRow.addChild(th);
        }
        thead.addChild(headerRow);
        table.addChild(thead);
        
        // Створення тіла таблиці
        LightElementNode tbody = new LightElementNode("tbody", DisplayType.BLOCK, ClosingType.PAIRED);
        
        String[][] data = {
            {"Іван", "25", "Київ"},
            {"Марія", "30", "Львів"},
            {"Петро", "28", "Одеса"}
        };
        
        for (String[] row : data) {
            LightElementNode tr = new LightElementNode("tr", DisplayType.BLOCK, ClosingType.PAIRED);
            for (String cell : row) {
                LightElementNode td = new LightElementNode("td", DisplayType.BLOCK, ClosingType.PAIRED);
                td.addChild(new LightTextNode(cell));
                tr.addChild(td);
            }
            tbody.addChild(tr);
        }
        table.addChild(tbody);
        
        // Створення списку
        LightElementNode ul = new LightElementNode("ul", DisplayType.BLOCK, ClosingType.PAIRED);
        ul.addClass("list");
        
        String[] items = {"Елемент 1", "Елемент 2", "Елемент 3"};
        for (String item : items) {
            LightElementNode li = new LightElementNode("li", DisplayType.BLOCK, ClosingType.PAIRED);
            li.addChild(new LightTextNode(item));
            ul.addChild(li);
        }
        
        // Виведення результатів
        System.out.println("--- HTML Таблиця ---");
        System.out.println(table.render());
        
        System.out.println("\n--- HTML Список ---");
        System.out.println(ul.render());
        
        System.out.println("\n--- InnerHTML таблиці ---");
        System.out.println(table.renderInner());
        
        System.out.println("\n--- Кількість дочірніх елементів таблиці: " + table.getChildCount() + " ---");
    }
}