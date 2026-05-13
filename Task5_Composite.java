import java.util.*;

// ============================================================
// БАЗОВІ КЛАСИ LIGHT HTML
// ============================================================
abstract class LightNode {
    // Lifecycle hooks
    public void onCreated() {}
    public void onInserted() {}
    public void onRemoved() {}
    public void onStylesApplied() {}
    public void onClassListApplied() {}
    public void onTextRendered() {}
    
    // Шаблонний метод
    public final String render() {
        onStylesApplied();
        onClassListApplied();
        String result = renderInternal();
        onTextRendered();
        return result;
    }
    
    protected abstract String renderInternal();
    public abstract String renderInner();
    
    // ============================================================
    // ВІДВІДУВАЧ (НОВИЙ КОД ДЛЯ PR #5)
    // ============================================================
    public abstract void accept(Visitor visitor);
}

class LightTextNode extends LightNode {
    private String text;
    public LightTextNode(String text) { 
        this.text = text;
        onCreated();
    }
    @Override protected String renderInternal() { return text; }
    @Override public String renderInner() { return text; }
    @Override public void onCreated() { System.out.println("[HOOK] TextNode created: " + text); }
    
    // ============================================================
    // ВІДВІДУВАЧ ДЛЯ TEXTNODE (НОВИЙ КОД ДЛЯ PR #5)
    // ============================================================
    @Override
    public void accept(Visitor visitor) {
        visitor.visit(this);
    }
    
    public String getText() { return text; }
}

enum DisplayType { BLOCK, INLINE }
enum ClosingType { SINGLE, PAIRED }

// ============================================================
// СТЕЙТ
// ============================================================
interface ElementState {
    String render(LightElementNode element);
}

class VisibleState implements ElementState {
    @Override
    public String render(LightElementNode element) {
        return element.renderOpenedTag() + element.renderInner() + element.renderClosedTag();
    }
}

class HiddenState implements ElementState {
    @Override
    public String render(LightElementNode element) {
        return "<!-- HIDDEN: " + element.getTagName() + " -->";
    }
}

class LightElementNode extends LightNode {
    private String tagName;
    private DisplayType displayType;
    private ClosingType closingType;
    private List<String> cssClasses;
    private List<LightNode> children;
    
    // Стейт
    private ElementState state = new VisibleState();
    
    public void setState(ElementState state) { this.state = state; }
    public ElementState getState() { return state; }
    public String getTagName() { return tagName; }
    
    // Команди
    private Stack<Command> commandHistory = new Stack<>();
    
    public void executeCommand(Command command) {
        command.execute();
        commandHistory.push(command);
    }
    
    public void undoLastCommand() {
        if (!commandHistory.isEmpty()) {
            commandHistory.pop().undo();
        }
    }
    
    public LightElementNode(String tagName, DisplayType displayType, ClosingType closingType) {
        this.tagName = tagName;
        this.displayType = displayType;
        this.closingType = closingType;
        this.cssClasses = new ArrayList<>();
        this.children = new ArrayList<>();
        onCreated();
    }
    
    public void addClass(String className) { cssClasses.add(className); onClassListApplied(); }
    public void removeClass(String className) { cssClasses.remove(className); onClassListApplied(); }
    public void addChild(LightNode child) { children.add(child); child.onInserted(); }
    public void removeChild(LightNode child) { children.remove(child); child.onRemoved(); }
    public List<LightNode> getChildren() { return children; }
    public int getChildCount() { return children.size(); }
    
    private String getClassString() {
        if (cssClasses.isEmpty()) return "";
        return " class=\"" + String.join(" ", cssClasses) + "\"";
    }
    
    public String renderOpenedTag() {
        return "<" + tagName + getClassString() + (closingType == ClosingType.SINGLE ? "/>" : ">");
    }
    
    public String renderClosedTag() {
        return closingType == ClosingType.PAIRED ? "</" + tagName + ">" : "";
    }
    
    @Override protected String renderInternal() {
        return state.render(this);
    }
    
    @Override public String renderInner() {
        if (closingType == ClosingType.SINGLE) return "";
        StringBuilder sb = new StringBuilder();
        for (LightNode child : children) sb.append(child.render());
        return sb.toString();
    }
    
    // Ітератори
    public Iterator<LightNode> depthFirstIterator() {
        return new DepthFirstIterator(this);
    }
    
    public Iterator<LightNode> breadthFirstIterator() {
        return new BreadthFirstIterator(this);
    }
    
    // ============================================================
    // ВІДВІДУВАЧ ДЛЯ ELEMENTNODE (НОВИЙ КОД ДЛЯ PR #5)
    // ============================================================
    @Override
    public void accept(Visitor visitor) {
        visitor.visit(this);
        for (LightNode child : children) {
            child.accept(visitor);
        }
    }
    
    @Override public void onCreated() { System.out.println("[HOOK] Element created: <" + tagName + ">"); }
    @Override public void onInserted() { System.out.println("[HOOK] Element inserted: <" + tagName + ">"); }
    @Override public void onStylesApplied() { System.out.println("[HOOK] Styles applied to <" + tagName + ">"); }
    @Override public void onClassListApplied() { System.out.println("[HOOK] Classes applied to <" + tagName + ">"); }
}

// ============================================================
// ІТЕРАТОРИ
// ============================================================
class DepthFirstIterator implements Iterator<LightNode> {
    private Stack<LightNode> stack = new Stack<>();
    public DepthFirstIterator(LightNode root) { stack.push(root); }
    @Override public boolean hasNext() { return !stack.isEmpty(); }
    @Override public LightNode next() {
        LightNode current = stack.pop();
        if (current instanceof LightElementNode) {
            List<LightNode> children = ((LightElementNode) current).getChildren();
            for (int i = children.size() - 1; i >= 0; i--) stack.push(children.get(i));
        }
        return current;
    }
}

class BreadthFirstIterator implements Iterator<LightNode> {
    private Queue<LightNode> queue = new LinkedList<>();
    public BreadthFirstIterator(LightNode root) { queue.add(root); }
    @Override public boolean hasNext() { return !queue.isEmpty(); }
    @Override public LightNode next() {
        LightNode current = queue.poll();
        if (current instanceof LightElementNode) {
            queue.addAll(((LightElementNode) current).getChildren());
        }
        return current;
    }
}

// ============================================================
// КОМАНДИ
// ============================================================
interface Command {
    void execute();
    void undo();
}

class AddChildCommand implements Command {
    private LightElementNode parent;
    private LightNode child;
    
    public AddChildCommand(LightElementNode parent, LightNode child) {
        this.parent = parent;
        this.child = child;
    }
    
    @Override
    public void execute() { parent.addChild(child); }
    @Override
    public void undo() { parent.removeChild(child); }
}

class RemoveChildCommand implements Command {
    private LightElementNode parent;
    private LightNode child;
    
    public RemoveChildCommand(LightElementNode parent, LightNode child) {
        this.parent = parent;
        this.child = child;
    }
    
    @Override
    public void execute() { parent.removeChild(child); }
    @Override
    public void undo() { parent.addChild(child); }
}

// ============================================================
// ВІДВІДУВАЧІ (НОВИЙ КОД ДЛЯ PR #5)
// ============================================================
interface Visitor {
    void visit(LightTextNode textNode);
    void visit(LightElementNode elementNode);
}

// Відвідувач для рендеру інформації про вузли
class RenderVisitor implements Visitor {
    private int depth = 0;
    
    @Override
    public void visit(LightTextNode textNode) {
        System.out.println("[Visitor] Текстовий вузол: \"" + textNode.getText() + "\"");
    }
    
    @Override
    public void visit(LightElementNode elementNode) {
        System.out.println("[Visitor] Елемент: <" + elementNode.getTagName() + ">, дітей: " + elementNode.getChildCount());
    }
}

// Відвідувач для підрахунку кількості вузлів
class CountNodesVisitor implements Visitor {
    private int textNodesCount = 0;
    private int elementNodesCount = 0;
    
    @Override
    public void visit(LightTextNode textNode) {
        textNodesCount++;
    }
    
    @Override
    public void visit(LightElementNode elementNode) {
        elementNodesCount++;
    }
    
    public int getTotalCount() { return textNodesCount + elementNodesCount; }
    public int getTextNodesCount() { return textNodesCount; }
    public int getElementNodesCount() { return elementNodesCount; }
    
    public void printReport() {
        System.out.println("=== ЗВІТ ВІДВІДУВАЧА ===");
        System.out.println("Текстових вузлів: " + textNodesCount);
        System.out.println("Елементних вузлів: " + elementNodesCount);
        System.out.println("ВСЬОГО вузлів: " + getTotalCount());
    }
}

// Відвідувач для пошуку елементів за назвою тега
class FindByTagVisitor implements Visitor {
    private String searchTag;
    private List<LightElementNode> foundElements = new ArrayList<>();
    
    public FindByTagVisitor(String searchTag) {
        this.searchTag = searchTag;
    }
    
    @Override
    public void visit(LightTextNode textNode) {
        // Не шукаємо в текстових вузлах
    }
    
    @Override
    public void visit(LightElementNode elementNode) {
        if (elementNode.getTagName().equals(searchTag)) {
            foundElements.add(elementNode);
        }
    }
    
    public List<LightElementNode> getFoundElements() { return foundElements; }
    public void printFound() {
        System.out.println("Знайдено елементів з тегом <" + searchTag + ">: " + foundElements.size());
        for (LightElementNode el : foundElements) {
            System.out.println("  - <" + el.getTagName() + ">");
        }
    }
}

// ============================================================
// ДЕМОНСТРАЦІЯ
// ============================================================
public class Task5_Composite {
    public static void main(String[] args) {
        System.out.println("=== 1. Шаблонний метод (Template Method) Demo ===");
        LightElementNode div = new LightElementNode("div", DisplayType.BLOCK, ClosingType.PAIRED);
        LightElementNode p = new LightElementNode("p", DisplayType.BLOCK, ClosingType.PAIRED);
        p.addChild(new LightTextNode("Hello, world!"));
        div.addChild(p);
        System.out.println(div.render());
        
        System.out.println("\n=== 2. Ітератор (Iterator) Demo ===");
        LightElementNode root = new LightElementNode("root", DisplayType.BLOCK, ClosingType.PAIRED);
        LightElementNode child1 = new LightElementNode("child1", DisplayType.BLOCK, ClosingType.PAIRED);
        child1.addChild(new LightTextNode("Текст child1"));
        root.addChild(child1);
        
        System.out.println("Обхід у глибину (DFS):");
        Iterator<LightNode> dfs = root.depthFirstIterator();
        while (dfs.hasNext()) {
            System.out.println("  → " + dfs.next().render());
        }
        
        System.out.println("\n=== 3. Команда (Command) Demo ===");
        LightElementNode container = new LightElementNode("container", DisplayType.BLOCK, ClosingType.PAIRED);
        LightElementNode newBlock = new LightElementNode("newBlock", DisplayType.BLOCK, ClosingType.PAIRED);
        newBlock.addChild(new LightTextNode("Новий блок!"));
        
        Command addCommand = new AddChildCommand(container, newBlock);
        container.executeCommand(addCommand);
        System.out.println("Після ADD: " + container.render());
        
        container.undoLastCommand();
        System.out.println("Після UNDO: " + container.render());
        
        System.out.println("\n=== 4. Стейт (State) Demo ===");
        LightElementNode secretDiv = new LightElementNode("secret", DisplayType.BLOCK, ClosingType.PAIRED);
        secretDiv.addChild(new LightTextNode("Конфіденційна інформація!"));
        
        System.out.println("VisibleState: " + secretDiv.render());
        secretDiv.setState(new HiddenState());
        System.out.println("HiddenState: " + secretDiv.render());
        secretDiv.setState(new VisibleState());
        
        // ============================================================
        // ДЕМОНСТРАЦІЯ ВІДВІДУВАЧІВ (НОВЕ ДЛЯ PR #5)
        // ============================================================
        System.out.println("\n=== 5. Відвідувач (Visitor) Demo ===");
        
        // Створюємо більш складне дерево для демонстрації
        LightElementNode body = new LightElementNode("body", DisplayType.BLOCK, ClosingType.PAIRED);
        LightElementNode header = new LightElementNode("header", DisplayType.BLOCK, ClosingType.PAIRED);
        LightElementNode main = new LightElementNode("main", DisplayType.BLOCK, ClosingType.PAIRED);
        LightElementNode footer = new LightElementNode("footer", DisplayType.BLOCK, ClosingType.PAIRED);
        
        header.addChild(new LightTextNode("Заголовок сайту"));
        main.addChild(new LightTextNode("Основний контент сторінки"));
        footer.addChild(new LightTextNode("Футер"));
        
        body.addChild(header);
        body.addChild(main);
        body.addChild(footer);
        
        System.out.println("--- RenderVisitor ---");
        RenderVisitor renderVisitor = new RenderVisitor();
        body.accept(renderVisitor);
        
        System.out.println("\n--- CountNodesVisitor ---");
        CountNodesVisitor countVisitor = new CountNodesVisitor();
        body.accept(countVisitor);
        countVisitor.printReport();
        
        System.out.println("\n--- FindByTagVisitor (пошук елементів <main> і <footer>) ---");
        FindByTagVisitor findMain = new FindByTagVisitor("main");
        body.accept(findMain);
        findMain.printFound();
        
        FindByTagVisitor findFooter = new FindByTagVisitor("footer");
        body.accept(findFooter);
        findFooter.printFound();
        
        System.out.println("\n========== ВСІ 5 ПАТЕРНІВ УСПІШНО ПРАЦЮЮТЬ! ==========");
    }
}
