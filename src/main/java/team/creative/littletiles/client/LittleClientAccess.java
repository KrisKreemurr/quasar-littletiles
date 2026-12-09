package team.creative.littletiles.client;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/** Hands the client player/level to common code typed as {@link Player} / {@link Level}. When common code reads
 * {@code Minecraft.getInstance().player} directly, the bytecode verifier loads {@code LocalPlayer} (and {@code ClientLevel} for the level) as
 * soon as the common class is used, which crashes a dedicated server. Only call these on the client. */
public final class LittleClientAccess {
    
    private LittleClientAccess() {}
    
    public static Player player() {
        return Minecraft.getInstance().player;
    }
    
    public static Level level() {
        return Minecraft.getInstance().level;
    }
}
