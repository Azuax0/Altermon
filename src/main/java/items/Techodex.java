package items;

import java.util.HashMap;
import java.util.Map;
import entities.*;

public class Techodex {
    private Map<String, AlterMonCreature> recordedAltermons;

    public Techodex() {
        recordedAltermons = new HashMap<>();
    }

    public void enregistrerAlterMon(AlterMonCreature alterMon) {
        recordedAltermons.put(alterMon.getName(), alterMon);
        System.out.println(alterMon.getName() + " enregistré dans le Techodex !");
    }

    public AlterMonCreature rechercher(String name) {
        return recordedAltermons.get(name);
    }
}
