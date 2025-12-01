package entities;

import java.util.EnumMap;
import java.util.Map;

/**
 * Tableau d'efficacité des types (orienté attaquant).
 * Règles demandées :
 * - Feu > Plante (x1.5) ; Feu < Eau (donc Eau > Feu x1.5, Feu -> Eau x0.75)
 * - Eau > Feu (x1.5) ; Eau < Plante (Plante -> Eau x1.5, Eau -> Plante x0.75)
 * - Plante > Eau (x1.5) ; Plante < Feu (Feu -> Plante x1.5, Plante -> Feu x0.75)
 * - Electrik > Eau (x1.5) ; Eau < Electrik (Eau -> Electrik x0.75)
 * - Psy > Normal (x1.5)
 * - Normal : x1 contre tout (par défaut)
 * - Legendaire : x2 contre tout le monde
 */
public final class TypeChart {
    private static final Map<Type, Map<Type, Double>> EFF = new EnumMap<>(Type.class);

    static {
        // Valeur par défaut : neutre (x1.0)
        for (Type atk : Type.values()) {
            EFF.put(atk, new EnumMap<>(Type.class));
            for (Type def : Type.values()) {
                EFF.get(atk).put(def, 1.0);
            }
        }

        // --- FEU / EAU / PLANTE ---
        set(Type.FEU,    Type.PLANTE,   1.5);  // Feu > Plante
        set(Type.PLANTE, Type.FEU,      0.75); // Plante < Feu

        set(Type.EAU,    Type.FEU,      1.5);  // Eau > Feu
        set(Type.FEU,    Type.EAU,      0.75); // Feu < Eau

        set(Type.PLANTE, Type.EAU,      1.5);  // Plante > Eau
        set(Type.EAU,    Type.PLANTE,   0.75); // Eau < Plante

        // --- ELECTRIK vs EAU ---
        set(Type.ELECTRIQUE, Type.EAU,     1.5); // Electrik > Eau
        set(Type.EAU,      Type.ELECTRIQUE,0.75);// Eau < Electrik

        // --- PSY vs NORMAL ---
        set(Type.PSY,    Type.NORMAL,   1.5);  // Psy > Normal
        // Normal attaquant : tout reste x1.0 (par défaut)

        // --- LEGENDAIRE : x2 contre tout ---
        for (Type def : Type.values()) {
            set(Type.LEGENDAIRE, def, 2.0);
        }
    }

    private static void set(Type attacker, Type defender, double mult) {
        EFF.get(attacker).put(defender, mult);
    }

    /** Renvoie le multiplicateur (ex. 0.75, 1.0, 1.5, 2.0) pour attaque type -> défense type. */
    public static double multiplier(Type attackType, Type defenderType) {
        return EFF.getOrDefault(attackType, Map.of())
                  .getOrDefault(defenderType, 1.0);
    }

    private TypeChart() {}
}
