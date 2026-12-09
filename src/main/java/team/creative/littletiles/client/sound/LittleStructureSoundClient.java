package team.creative.littletiles.client.sound;

import net.minecraft.client.Minecraft;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import team.creative.creativecore.client.sound.EntitySound;
import team.creative.littletiles.common.entity.animation.LittleAnimationEntity;

/** Client-only sound playback for structures. Kept out of common classes so a dedicated server never has to load client sound classes
 * (NeoForge 26.x no longer strips {@code @OnlyIn(Dist.CLIENT)} members, and the bytecode verifier loads {@code SoundInstance} as soon as a
 * common class contains {@code new EntitySound(...)}). Only call this from code that runs on the client. */
public final class LittleStructureSoundClient {

    private LittleStructureSoundClient() {}

    public static void playOnEntity(SoundEvent event, LittleAnimationEntity entity, float volume, float pitch) {
        Minecraft.getInstance().getSoundManager().play(new EntitySound(event, entity, volume, pitch, SoundSource.BLOCKS));
    }
}
