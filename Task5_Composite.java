import java.util.*;

// ============================================================
// БАЗОВІ КЛАСИ LIGHT HTML (з попередніх PR)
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
}

enum DisplayType { BLOCK, INLINE }
enum ClosingType { SINGLE, PAIRED }

// ============================================================
// СТЕЙТ (НОВИЙ КОД ДЛЯ PR #4)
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
        return "<!-- HIDDEN: " + element.getTagName() + " (прихований елемент) -->";
    }
}

class LightElementNode extends LightNode {
    private String tagName;
    private DisplayType displayType;
    private ClosingType closingType;
    private List<String> cssClasses;
    private List<LightNode> children;
    
    // Стейт (НОВИЙ КОД ДЛЯ PR #4)
    private ElementState state = new VisibleState();
    
    public void setState(ElementState state) {
        this.state = state;
        System.out.println("[STATE] Елемент <" + tagName + "> змінив стан на: " + state.getClass().getSimpleName());
    }
    
    public ElementState getState() {
        return state;
    }
    
    public String getTagName() {
        return tagName;
    }
    
    // Команди (з PR #3)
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
        // Делегування рендеру поточному стану (головна частина патерну State)
        return state.render(this);
    }
    
    @Override public String renderInner() {
        if (closingType == ClosingType.SINGLE) return "";
        StringBuilder sb = new StringBuilder();
        for (LightNode child : children) sb.append(child.render());
        return sb.toString();
    }
    
    // Ітератори (з PR #2)
    public Iterator<LightNode> depthFirstIterator() {
        return new DepthFirstIterator(this);
    }
    
    public Iterator<LightNode> breadthFirstIterator() {
        return new BreadthFirstIterator(this);
    }
    
    @Override public void onCreated() { System.out.println("[HOOK] Element created: <" + tagName + ">"); }
    @Override public void onInserted() { System.out.println("[HOOK] Element inserted: <" + tagName + ">"); }
    @Override public void onStylesApplied() { System.out.println("[HOOK] Styles applied to <" + tagName + ">"); }
    @Override public void onClassListApplied() { System.out.println("[HOOK] Classes applied to <" + tagName + ">"); }
}

// ============================================================
// ІТЕРАТОРИ (з PR #2)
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
// КОМАНДИ (з PR #3)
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
    public void execute() {
        parent.addChild(child);
    }
    
    @Override
    public void undo() {
        parent.removeChild(child);
    }
}

class RemoveChildCommand implements Command {
    private LightElementNode parent;
    private LightNode child;
    
    public RemoveChildCommand(LightElementNode parent, LightNode child) {
        this.parent = parent;
        this.child = child;
    }
    
    @Override
    public void execute() {
        parent.removeChild(child);
    }
    
    @Override
    public void undo() {
        parent.addChild(child);
    }
}

// ============================================================
// ДЕМОНСТРАЦІЯ
// ============================================================
public class Task5_Composite {
    public static void main(String[] args) {
        System.out.println("=== Шаблонний метод (Template Method) Demo ===");
        LightElementNode div = new LightElementNode("div", DisplayType.BLOCK, ClosingType.PAIRED);
        LightElementNode p = new LightElementNode("p", DisplayType.BLOCK, ClosingType.PAIRED);
        p.addChild(new LightTextNode("Hello, world!"));
        div.addChild(p);
        System.out.println(div.render());
        
        System.out.println("\n=== Ітератор (Iterator) Demo ===");
        LightElementNode root = new LightElementNode("root", DisplayType.BLOCK, ClosingType.PAIRED);
        LightElementNode child1 = new LightElementNode("child1", DisplayType.BLOCK, ClosingType.PAIRED);
        child1.addChild(new LightTextNode("Текст child1"));
        root.addChild(child1);
        
        System.out.println("Обхід у глибину (DFS):");
        Iterator<LightNode> dfs = root.depthFirstIterator();
        while (dfs.hasNext()) {
            System.out.println("  → " + dfs.next().render());
        }
        
        System.out.println("\n=== Команда (Command) Demo ===");
        LightElementNode container = new LightElementNode("container", DisplayType.BLOCK, ClosingType.PAIRED);
        LightElementNode newBlock = new LightElementNode("newBlock", DisplayType.BLOCK, ClosingType.PAIRED);
        newBlock.addChild(new LightTextNode("Новий блок!"));
        
        Command addCommand = new AddChildCommand(container, newBlock);
        container.executeCommand(addCommand);
        System.out.println("Після ADD: " + container.render());
        
        container.undoLastCommand();
        System.out.println("Після UNDO: " + container.render());
        
        // ============================================================
        // ДЕМОНСТРАЦІЯ СТЕЙТУ (НОВЕ ДЛЯ PR #4)
        // ============================================================
        System.out.println("\n=== Стейт (State) Demo ===");
        LightElementNode secretDiv = new LightElementNode("secret", DisplayType.BLOCK, ClosingType.PAIRED);
        secretDiv.addChild(new LightTextNode("Це конфіденційна інформація!"));
        secretDiv.addClass("top-secret");
        
        System.out.println("\n1. Видимий стан (VisibleState):");
        System.out.println(secretDiv.render());
        
        System.out.println("\n2. Змінюємо стан на прихований (HiddenState):");
        secretDiv.setState(new HiddenState());
        System.out.println(secretDiv.render());
        
        System.out.println("\n3. Повертаємо у видимий стан:");
        secretDiv.setState(new VisibleState());
        System.out.println(secretDiv.render());
        
        System.out.println("\n4. Демонстрація роботи State з вкладеними елементами:");
        LightElementNode wrapper = new LightElementNode("wrapper", DisplayType.BLOCK, ClosingType.PAIRED);
        LightElementNode inner = new LightElementNode("inner", DisplayType.BLOCK, ClosingType.PAIRED);
        inner.addChild(new LightTextNode("Внутрішній текст"));
        wrapper.addChild(inner);
        
        System.out.println("До зміни стану wrapper:");
        System.out.println(wrapper.render());
        
        System.out.println("\nЗмінюємо стан wrapper на HiddenState:");
        wrapper.setState(new HiddenState());
        System.out.println(wrapper.render());
    }
}
