import java.util.*;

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
    
    @Override protected String renderInternal() {
        StringBuilder sb = new StringBuilder();
        sb.append("<").append(tagName).append(getClassString());
        if (closingType == ClosingType.SINGLE) {
            sb.append("/>");
        } else {
            sb.append(">");
            for (LightNode child : children) sb.append(child.render());
            sb.append("</").append(tagName).append(">");
        }
        return sb.toString();
    }
    
    @Override public String renderInner() {
        if (closingType == ClosingType.SINGLE) return "";
        StringBuilder sb = new StringBuilder();
        for (LightNode child : children) sb.append(child.render());
        return sb.toString();
    }
    
    @Override public void onCreated() { System.out.println("[HOOK] Element created: <" + tagName + ">"); }
    @Override public void onInserted() { System.out.println("[HOOK] Element inserted: <" + tagName + ">"); }
    @Override public void onStylesApplied() { System.out.println("[HOOK] Styles applied to <" + tagName + ">"); }
    @Override public void onClassListApplied() { System.out.println("[HOOK] Classes applied to <" + tagName + ">"); }
}

public class Task5_Composite {
    public static void main(String[] args) {
        System.out.println("=== Template Method Demo ===");
        LightElementNode div = new LightElementNode("div", DisplayType.BLOCK, ClosingType.PAIRED);
        LightElementNode p = new LightElementNode("p", DisplayType.BLOCK, ClosingType.PAIRED);
        p.addChild(new LightTextNode("Hello, world!"));
        div.addChild(p);
        System.out.println(div.render());
    }
}
