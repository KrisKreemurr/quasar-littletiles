package team.creative.littletiles.client.render.particle;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.level.Level;
import team.creative.creativecore.common.util.math.vec.Vec3d;
import team.creative.littletiles.common.entity.particle.LittleParticle;
import team.creative.littletiles.common.structure.type.premade.LittleParticleEmitter.ParticleSettings;

/** Client-only: adds a {@link LittleParticle} to the particle engine. Kept out of common classes so a dedicated server never has to load
 * client particle classes (the bytecode verifier loads {@code Particle} as soon as a common class passes a {@code new LittleParticle(...)}
 * to the particle engine). Only call this on the client. */
public final class LittleParticleSpawner {
    
    private LittleParticleSpawner() {}
    
    public static void spawn(Level level, Vec3d pos, Vec3d speed, ParticleSettings settings) {
        Minecraft.getInstance().particleEngine.add(new LittleParticle((ClientLevel) level, pos, speed, settings));
    }
}
