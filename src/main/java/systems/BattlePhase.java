package systems;

public enum BattlePhase {
    ACTION_SELECT,   // Choix: ATTAQUE / SAC / ALTERMONS / FUITE
    MOVE_SELECT,     // Choix de la capacité (4)
    MESSAGE,         // Affichage messages (typewriter + ▶)
    TURN_START,      // Décide l’ordre (initiative)
    PLAYER_MOVE,     // Anim + dégâts joueur
    ENEMY_MOVE,      // Anim + dégâts ennemi
    CHECK_END,       // KO / fuite ?
    VICTORY,         // Fin: victoire
    DEFEAT,          // Fin: défaite
    ESCAPED          // Fin: fuite
}
