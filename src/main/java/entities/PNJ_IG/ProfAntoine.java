package entities.PNJ_IG;

import entities.*;
import systems.*;

public class ProfAntoine extends PNJ {
    public ProfAntoine() {
        super(DialogueLoader.loadPNJ("/dialogues/ProfAntoine.json"));
    }
}
