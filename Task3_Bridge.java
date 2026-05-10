// Інтерфейс рендерера (Bridge)
interface Renderer {
    void renderCircle(double radius);
    void renderSquare(double side);
    void renderTriangle(double base, double height);
}

// Растровий рендерер
class RasterRenderer implements Renderer {
    @Override
    public void renderCircle(double radius) {
        System.out.println("Малюємо коло радіусом " + radius + " як пікселі (растрова графіка)");
    }
    
    @Override
    public void renderSquare(double side) {
        System.out.println("Малюємо квадрат зі стороною " + side + " як пікселі (растрова графіка)");
    }
    
    @Override
    public void renderTriangle(double base, double height) {
        System.out.println("Малюємо трикутник (основа=" + base + ", висота=" + height + ") як пікселі (растрова графіка)");
    }
}

// Векторний рендерер
class VectorRenderer implements Renderer {
    @Override
    public void renderCircle(double radius) {
        System.out.println("Малюємо коло радіусом " + radius + " як вектори (векторна графіка)");
    }
    
    @Override
    public void renderSquare(double side) {
        System.out.println("Малюємо квадрат зі стороною " + side + " як вектори (векторна графіка)");
    }
    
    @Override
    public void renderTriangle(double base, double height) {
        System.out.println("Малюємо трикутник (основа=" + base + ", висота=" + height + ") як вектори (векторна графіка)");
    }
}

// Абстрактний клас Shape
abstract class Shape {
    protected Renderer renderer;
    
    public Shape(Renderer renderer) {
        this.renderer = renderer;
    }
    
    public abstract void draw();
    public abstract void resize(double factor);
}

// Конкретні фігури
class Circle extends Shape {
    private double radius;
    
    public Circle(Renderer renderer, double radius) {
        super(renderer);
        this.radius = radius;
    }
    
    @Override
    public void draw() {
        renderer.renderCircle(radius);
    }
    
    @Override
    public void resize(double factor) {
        radius *= factor;
        System.out.println("Коло змінено. Новий радіус: " + radius);
    }
}

class Square extends Shape {
    private double side;
    
    public Square(Renderer renderer, double side) {
        super(renderer);
        this.side = side;
    }
    
    @Override
    public void draw() {
        renderer.renderSquare(side);
    }
    
    @Override
    public void resize(double factor) {
        side *= factor;
        System.out.println("Квадрат змінено. Нова сторона: " + side);
    }
}

class Triangle extends Shape {
    private double base;
    private double height;
    
    public Triangle(Renderer renderer, double base, double height) {
        super(renderer);
        this.base = base;
        this.height = height;
    }
    
    @Override
    public void draw() {
        renderer.renderTriangle(base, height);
    }
    
    @Override
    public void resize(double factor) {
        base *= factor;
        height *= factor;
        System.out.println("Трикутник змінено. Нова основа: " + base + ", нова висота: " + height);
    }
}

// Демонстрація
public class Task3_Bridge {
    public static void main(String[] args) {
        System.out.println("=== Завдання 3: Міст (Bridge) ===\n");
        
        System.out.println("--- Растрова графіка ---");
        Renderer raster = new RasterRenderer();
        
        Shape circle1 = new Circle(raster, 5);
        Shape square1 = new Square(raster, 10);
        Shape triangle1 = new Triangle(raster, 8, 6);
        
        circle1.draw();
        square1.draw();
        triangle1.draw();
        
        System.out.println("\n--- Векторна графіка ---");
        Renderer vector = new VectorRenderer();
        
        Shape circle2 = new Circle(vector, 7);
        Shape square2 = new Square(vector, 15);
        Shape triangle2 = new Triangle(vector, 10, 8);
        
        circle2.draw();
        square2.draw();
        triangle2.draw();
        
        System.out.println("\n--- Зміна розмірів ---");
        circle2.resize(2);
        circle2.draw();
    }
}