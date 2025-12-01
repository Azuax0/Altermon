package systems;

import entities.AlterMonCreature;
import entities.Player;
import java.util.ArrayList;
import java.util.List;

public class StorageSystem {

    private static final List<AlterMonCreature> stored = new ArrayList<>();

    public static void store(AlterMonCreature mon) {
        if (mon != null) stored.add(mon);
    }

    public static boolean moveFromStorageToTeam(Player player, AlterMonCreature mon) {
        if (player == null || mon == null) return false;
        if (player.getTeam().size() >= 6) return false;
        int idx = stored.indexOf(mon);
        if (idx < 0) return false;
        stored.remove(idx);
        player.getTeam().add(mon);
        return true;
    }

    public static boolean sendTeamMonToStorage(Player player, AlterMonCreature mon) {
        if (player == null || mon == null) return false;
        int idx = player.getTeam().indexOf(mon);
        if (idx < 0) return false;
        player.getTeam().remove(idx);
        stored.add(mon);
        return true;
    }

    /** Swap a stored Altermon with one in the player's team. */
    public static boolean swapWithTeam(Player player, AlterMonCreature storedMon, AlterMonCreature teamMon) {
        if (player == null || storedMon == null || teamMon == null) return false;
        int sIdx = stored.indexOf(storedMon);
        int tIdx = player.getTeam().indexOf(teamMon);
        if (sIdx < 0 || tIdx < 0) return false;
        stored.set(sIdx, teamMon);
        player.getTeam().set(tIdx, storedMon);
        return true;
    }

    public static List<AlterMonCreature> getStored() {
        return stored;
    }

    public static void setStored(List<AlterMonCreature> list) {
        stored.clear();
        if (list != null) stored.addAll(list);
    }
}
