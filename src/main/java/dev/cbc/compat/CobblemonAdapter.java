package dev.cbc.compat;

import com.cobblemon.mod.common.client.CobblemonClient;
import com.cobblemon.mod.common.client.battle.ActiveClientBattlePokemon;
import com.cobblemon.mod.common.client.battle.ClientBattle;
import com.cobblemon.mod.common.client.battle.ClientBattleSide;
import com.cobblemon.mod.common.entity.pokemon.PokemonEntity;
import com.cobblemon.mod.common.item.PokeBallItem;
import net.minecraft.client.Minecraft;

import java.util.Comparator;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * ÚNICO lugar que toca la API de Cobblemon (además de los dos mixins).
 * VERIFICAR contra tu JAR: se escribió leyendo el código de la 1.6.0.
 */
public final class CobblemonAdapter {
    private CobblemonAdapter() {}

    public record Snapshot(UUID battleId, boolean wild, boolean minimised,
                           PokemonEntity ally, PokemonEntity enemy) {}

    /** null = sin batalla (o solo espectando). */
    public static Snapshot read() {
        ClientBattle battle = CobblemonClient.INSTANCE.getBattle();
        Minecraft mc = Minecraft.getInstance();
        if (battle == null || battle.getSpectating() || mc.level == null || mc.player == null) return null;

        // side1 es siempre el bando del jugador local (BattleInitializeHandler)
        Set<String> enemySpecies = species(battle.getSide2());
        PokemonEntity ally = null;
        PokemonEntity enemy = null;

        for (var entity : mc.level.entitiesForRendering()) {
            if (!(entity instanceof PokemonEntity mon)) continue;
            if (!battle.getBattleId().equals(mon.getBattleId()) || mon.isRemoved()) continue;
            if (mc.player.getUUID().equals(mon.getOwnerUUID())) {
                ally = closest(ally, mon);
            } else if (enemySpecies.contains(path(mon.getEntityData().get(PokemonEntity.getSPECIES())))) {
                enemy = closest(enemy, mon);
            }
        }
        return new Snapshot(battle.getBattleId(), battle.isPvW(), battle.getMinimised(), ally, enemy);
    }

    public static boolean holdingPokeBall() {
        var player = Minecraft.getInstance().player;
        return player != null && (player.getMainHandItem().getItem() instanceof PokeBallItem
                || player.getOffhandItem().getItem() instanceof PokeBallItem);
    }

    /** En dobles elige siempre el mismo para que el plano no salte. */
    private static PokemonEntity closest(PokemonEntity current, PokemonEntity candidate) {
        if (current == null) return candidate;
        return Comparator.<PokemonEntity>comparingInt(e -> e.getId()).compare(current, candidate) <= 0
                ? current : candidate;
    }

    private static Set<String> species(ClientBattleSide side) {
        Set<String> names = new HashSet<>();
        for (ActiveClientBattlePokemon active : side.getActiveClientBattlePokemon()) {
            if (active.getBattlePokemon() == null) continue;
            String species = active.getBattlePokemon().getProperties().getSpecies();
            if (species != null) names.add(path(species));
        }
        return names;
    }

    private static String path(String id) {
        return id.substring(id.indexOf(':') + 1);
    }
}
