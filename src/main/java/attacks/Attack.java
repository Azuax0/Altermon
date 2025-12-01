package attacks;

import entities.Type;

public class Attack {
    private final String name;
    private final Type type;
    private final int power;
    private final int accuracy; // 0..100

    public Attack(String name, Type type, int power, int accuracy) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("name required");
        if (type == null) throw new IllegalArgumentException("type required");
        if (power < 0) throw new IllegalArgumentException("power >= 0");
        if (accuracy < 0 || accuracy > 100) throw new IllegalArgumentException("accuracy 0..100");
        this.name = name;
        this.type = type;
        this.power = power;
        this.accuracy = accuracy;
    }

    public String getName() { return name; }
    public Type getType() { return type; }
    public int getPower() { return power; }
    public int getAccuracy() { return accuracy; }
}
