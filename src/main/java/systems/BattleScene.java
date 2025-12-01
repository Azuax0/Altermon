package systems;

import entities.AlterMonCreature;
import entities.Player;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.geometry.Pos;
import systems.battle.BattleOutcome;

import java.util.List;
import java.util.function.Consumer;

public class BattleScene extends Scene {
    public BattleScene(AlterMonCreature playerMon, AlterMonCreature enemyMon) {
        this((Consumer<BattleOutcome>) null, playerMon, List.of(enemyMon));
    }

    public BattleScene(Runnable onBattleExit, AlterMonCreature playerMon, AlterMonCreature enemyMon) {
        this(onBattleExit == null ? null : outcome -> onBattleExit.run(), playerMon, List.of(enemyMon));
    }

    public BattleScene(Consumer<BattleOutcome> onBattleEnd, AlterMonCreature playerMon, AlterMonCreature enemyMon) {
        this(onBattleEnd, null, playerMon, List.of(enemyMon), false);
    }

    public BattleScene(Consumer<BattleOutcome> onBattleEnd, AlterMonCreature playerMon, List<AlterMonCreature> enemyTeam) {
        this(onBattleEnd, null, playerMon, enemyTeam, false);
    }

    public BattleScene(Consumer<BattleOutcome> onBattleEnd, Player player, AlterMonCreature playerMon, List<AlterMonCreature> enemyTeam, boolean trainerBattle) {
        super(buildRoot(onBattleEnd, player, playerMon, enemyTeam, trainerBattle), 960, 540);
    }

    private static StackPane buildRoot(Consumer<BattleOutcome> onBattleEnd, Player player, AlterMonCreature playerMon, List<AlterMonCreature> enemyTeam, boolean trainerBattle) {
        BattleUI ui = new BattleUI(playerMon, enemyTeam, player, trainerBattle, onBattleEnd);
        StackPane root = new StackPane(ui);
        root.setAlignment(Pos.CENTER);
        ui.prefWidthProperty().bind(root.widthProperty());
        ui.prefHeightProperty().bind(root.heightProperty());
        return root;
    }
}
