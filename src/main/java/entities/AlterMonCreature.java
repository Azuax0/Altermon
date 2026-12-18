package entities;

import attacks.Attack;
import entities.battle.AttackResult;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class AlterMonCreature {
    private final String name;
    private final Type type;
    private int level;
    private int maxHp;
    private final int hpPerLevel;
    private int currentHp;
    private final int speed;
    private List<Attack> attacks = new ArrayList<>();
    private transient Random rng = new Random();
    private static final int MAX_LEVEL = 100;
    private int totalExperience;

    public AlterMonCreature(String name, Type type, int level, int maxHp) {
        this(name, type, level, maxHp, Math.max(10, level * 4));
    }

    public AlterMonCreature(String name, Type type, int level, int maxHp, int speed) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("name required");
        if (type == null) throw new IllegalArgumentException("type required");
        if (level <= 0) throw new IllegalArgumentException("level > 0");
        if (maxHp <= 0) throw new IllegalArgumentException("maxHp > 0");
        if (speed <= 0) throw new IllegalArgumentException("speed > 0");
        this.name = name;
        this.type = type;
        this.level = level;
        this.maxHp = maxHp;
        this.hpPerLevel = Math.max(2, (int) Math.round(maxHp / (double) level));
        this.currentHp = maxHp;
        this.speed = speed;
        this.totalExperience = xpForLevel(level);
    }

    // === API EN ===
    public void learnAttack(Attack a){
        if (a != null && mutableAttacks().size() < 4) mutableAttacks().add(a);
    }

    /** Damage stays deferred until the animation applies its result. */
    public AttackResult attackDetailed(AlterMonCreature target, Attack move) {
        return attackDetailed(target, move, rng(), 1.0);
    }

    /** Shared deterministic battle calculation; the multiplier supports guard/focus. */
    public AttackResult attackDetailed(AlterMonCreature target, Attack move, Random random, double damageMultiplier) {
        if (target == null || move == null || isKO()) {
            return new AttackResult(false, 0, "Action impossible.", target, move, 1.0);
        }
        double effectiveness = TypeChart.multiplier(move.getType(), target.type);
        if (random.nextInt(100) >= move.getAccuracy()) {
            return new AttackResult(false, 0,
                    name + " utilise " + move.getName() + "… mais l'attaque a raté !",
                    target, move, effectiveness);
        }
        int damage = Math.max(0, (int) Math.round(move.getPower() * (level / 10.0)
                * effectiveness * Math.max(0, damageMultiplier)));
        if (move.getPower() > 0 && damageMultiplier > 0) damage = Math.max(1, damage);
        String efficiency = effectiveness >= 1.99 ? " Ultra efficace !"
                : effectiveness > 1.0 ? " Super efficace !"
                : effectiveness < 1.0 ? " Peu efficace…" : "";
        String message = name + " utilise " + move.getName() + " : " + damage + " dégâts." + efficiency;
        return new AttackResult(true, damage, message, target, move, effectiveness);
    }
    public void setCurrentHp(int value) {
        int v = Math.max(0, Math.min(value, getMaxHp()));
        this.currentHp = v;
    }

    public void setHp(int value) {
        setCurrentHp(value);
    }

    public ExperienceGain addExperience(int amount) {
        ensureExperienceFloor();
        if (amount <= 0 || isMaxLevel()) {
            return new ExperienceGain(0, 0);
        }
        int applied = Math.min(amount, xpForLevel(MAX_LEVEL) - totalExperience);
        totalExperience += applied;
        int startLevel = level;
        while (!isMaxLevel() && totalExperience >= xpForLevel(level + 1)) {
            level++;
        }
        int levelsGained = level - startLevel;
        applyLevelGains(levelsGained);
        return new ExperienceGain(applied, levelsGained);
    }

    /** Legacy: conserve la signature existante et log en console. */
    public int attack(AlterMonCreature target, Attack move){
        AttackResult res = attackDetailed(target, move);
        System.out.println(res.getMessage());
        res.apply();
        return res.getDamage();
    }

    public void takeDamage(int raw){ if (raw>0) currentHp = Math.max(0, currentHp - raw); }
    public void heal(int amt){ if (amt>0) currentHp = Math.min(maxHp, currentHp + amt); }
    public boolean isKO(){ return currentHp <= 0; }

    public String getName(){ return name; }
    public Type getType(){ return type; }
    public int getLevel(){ return level; }
    public int getMaxHp(){ return maxHp; }
    public int getCurrentHp(){ return currentHp; }
    public int getSpeed(){ return speed; }
    public List<Attack> getAttacks(){ return List.copyOf(mutableAttacks()); }
    public int getTotalExperience() { return totalExperience; }
    public int getXpIntoCurrentLevel() {
        ensureExperienceFloor();
        if (isMaxLevel()) return 0;
        return totalExperience - xpForLevel(level);
    }
    public int getXpNeededForNextLevel() {
        if (isMaxLevel()) return 0;
        return xpForLevel(level + 1) - xpForLevel(level);
    }
    public double getXpProgress() {
        if (isMaxLevel()) return 1.0;
        int needed = getXpNeededForNextLevel();
        if (needed <= 0) return 0;
        return Math.max(0, Math.min(1, getXpIntoCurrentLevel() / (double) needed));
    }
    public boolean isMaxLevel() {
        return level >= MAX_LEVEL;
    }

    // === Aliases FR pour compat (à retirer plus tard) ===
    @Deprecated public void apprendreAttaque(Attack a){ learnAttack(a); }
    @Deprecated public int attaquer(AlterMonCreature c, Attack a){ return attack(c,a); }
    @Deprecated public void subirDegats(int v){ takeDamage(v); }
    @Deprecated public void soigner(int v){ heal(v); }
    @Deprecated public boolean estKO(){ return isKO(); }
    @Deprecated public int getPvMax(){ return getMaxHp(); }
    @Deprecated public int getPvActuel(){ return getCurrentHp(); }

    private Random rng() {
        if (rng == null) {
            rng = new Random();
        }
        return rng;
    }

    private List<Attack> mutableAttacks() {
        if (attacks == null) {
            attacks = new ArrayList<>();
        }
        return attacks;
    }

    private static int xpForLevel(int lvl) {
        if (lvl <= 1) return 0;
        int clamped = Math.min(Math.max(lvl, 1), MAX_LEVEL + 1);
        return (int) Math.pow(clamped, 3);
    }

    private void ensureExperienceFloor() {
        int min = xpForLevel(level);
        if (totalExperience < min) {
            totalExperience = min;
        }
    }

    private void applyLevelGains(int levelsGained) {
        if (levelsGained <= 0) return;
        int perLevel = hpPerLevel > 0
                ? hpPerLevel
                : Math.max(2, Math.max(1, maxHp / Math.max(1, level))); // fallback for older saves
        int hpGain = levelsGained * perLevel;
        maxHp += hpGain;
        currentHp = Math.min(maxHp, currentHp + hpGain);
    }

    /**
     * Utility mainly for wild encounters: clamps the creature to a target level
     * and rebuilds stats accordingly. Handles both upward and downward scaling.
     */
    public void setLevelForEncounter(int targetLevel) {
        int clamped = Math.max(1, Math.min(targetLevel, MAX_LEVEL));
        if (clamped == level) return;

        int perLevel = hpPerLevel > 0
                ? hpPerLevel
                : Math.max(2, Math.max(1, maxHp / Math.max(1, level)));
        int baseHpAtLevelOne = Math.max(5, maxHp - perLevel * (level - 1));

        if (clamped > level) {
            int levelsGained = clamped - level;
            level = clamped;
            applyLevelGains(levelsGained);
        } else {
            level = clamped;
            maxHp = baseHpAtLevelOne + perLevel * (level - 1);
            currentHp = maxHp;
        }
        totalExperience = xpForLevel(level);
    }

    public record ExperienceGain(int appliedXp, int levelsGained) { }
}
