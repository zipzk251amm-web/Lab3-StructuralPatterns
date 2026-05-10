import java.util.*;

// Базовий інтерфейс героя
interface Hero {
    String getDescription();
    int getPower();
    int getDefense();
}

// Конкретні герої
class Warrior implements Hero {
    @Override
    public String getDescription() {
        return "Воїн";
    }
    
    @Override
    public int getPower() {
        return 80;
    }
    
    @Override
    public int getDefense() {
        return 70;
    }
}

class Mage implements Hero {
    @Override
    public String getDescription() {
        return "Маг";
    }
    
    @Override
    public int getPower() {
        return 95;
    }
    
    @Override
    public int getDefense() {
        return 30;
    }
}

class Paladin implements Hero {
    @Override
    public String getDescription() {
        return "Паладин";
    }
    
    @Override
    public int getPower() {
        return 75;
    }
    
    @Override
    public int getDefense() {
        return 85;
    }
}

// Базовий декоратор
abstract class HeroDecorator implements Hero {
    protected Hero decoratedHero;
    
    public HeroDecorator(Hero hero) {
        this.decoratedHero = hero;
    }
    
    @Override
    public String getDescription() {
        return decoratedHero.getDescription();
    }
    
    @Override
    public int getPower() {
        return decoratedHero.getPower();
    }
    
    @Override
    public int getDefense() {
        return decoratedHero.getDefense();
    }
}

// Конкретні декоратори - одяг
class Helmet extends HeroDecorator {
    public Helmet(Hero hero) {
        super(hero);
    }
    
    @Override
    public String getDescription() {
        return decoratedHero.getDescription() + " + Шолом";
    }
    
    @Override
    public int getDefense() {
        return decoratedHero.getDefense() + 15;
    }
}

class Armor extends HeroDecorator {
    public Armor(Hero hero) {
        super(hero);
    }
    
    @Override
    public String getDescription() {
        return decoratedHero.getDescription() + " + Броня";
    }
    
    @Override
    public int getDefense() {
        return decoratedHero.getDefense() + 25;
    }
}

// Зброя
class Sword extends HeroDecorator {
    public Sword(Hero hero) {
        super(hero);
    }
    
    @Override
    public String getDescription() {
        return decoratedHero.getDescription() + " + Меч";
    }
    
    @Override
    public int getPower() {
        return decoratedHero.getPower() + 20;
    }
}

class Staff extends HeroDecorator {
    public Staff(Hero hero) {
        super(hero);
    }
    
    @Override
    public String getDescription() {
        return decoratedHero.getDescription() + " + Посох";
    }
    
    @Override
    public int getPower() {
        return decoratedHero.getPower() + 30;
    }
}

// Артефакти
class RingOfPower extends HeroDecorator {
    public RingOfPower(Hero hero) {
        super(hero);
    }
    
    @Override
    public String getDescription() {
        return decoratedHero.getDescription() + " + Кільце Влади";
    }
    
    @Override
    public int getPower() {
        return decoratedHero.getPower() + 50;
    }
    
    @Override
    public int getDefense() {
        return decoratedHero.getDefense() + 20;
    }
}

class AmuletOfProtection extends HeroDecorator {
    public AmuletOfProtection(Hero hero) {
        super(hero);
    }
    
    @Override
    public String getDescription() {
        return decoratedHero.getDescription() + " + Амулет Захисту";
    }
    
    @Override
    public int getDefense() {
        return decoratedHero.getDefense() + 30;
    }
}

// Демонстрація
public class Task2_Decorator {
    public static void main(String[] args) {
        System.out.println("=== Завдання 2: Декоратор ===\n");
        
        // Створення героїв з різним інвентарем
        System.out.println("--- Воїн з екіпіруванням ---");
        Hero warrior = new Warrior();
        warrior = new Helmet(warrior);
        warrior = new Armor(warrior);
        warrior = new Sword(warrior);
        warrior = new RingOfPower(warrior);
        
        System.out.println("Герой: " + warrior.getDescription());
        System.out.println("Сила: " + warrior.getPower());
        System.out.println("Захист: " + warrior.getDefense());
        
        System.out.println("\n--- Маг з екіпіруванням ---");
        Hero mage = new Mage();
        mage = new Staff(mage);
        mage = new Helmet(mage);
        mage = new AmuletOfProtection(mage);
        mage = new RingOfPower(mage);
        
        System.out.println("Герой: " + mage.getDescription());
        System.out.println("Сила: " + mage.getPower());
        System.out.println("Захист: " + mage.getDefense());
        
        System.out.println("\n--- Паладин з екіпіруванням ---");
        Hero paladin = new Paladin();
        paladin = new Helmet(paladin);
        paladin = new Armor(paladin);
        paladin = new Sword(paladin);
        paladin = new AmuletOfProtection(paladin);
        
        System.out.println("Герой: " + paladin.getDescription());
        System.out.println("Сила: " + paladin.getPower());
        System.out.println("Захист: " + paladin.getDefense());
        
        // Демонстрація використання декількох екземплярів
        System.out.println("\n--- Декілька декораторів на одному герої ---");
        Hero superWarrior = new Warrior();
        superWarrior = new Helmet(superWarrior);
        superWarrior = new Armor(superWarrior);
        superWarrior = new Sword(superWarrior);
        superWarrior = new RingOfPower(superWarrior);
        superWarrior = new AmuletOfProtection(superWarrior);
        
        System.out.println("Герой: " + superWarrior.getDescription());
        System.out.println("Сила: " + superWarrior.getPower());
        System.out.println("Захист: " + superWarrior.getDefense());
    }
}