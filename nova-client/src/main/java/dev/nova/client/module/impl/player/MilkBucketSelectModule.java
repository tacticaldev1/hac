package dev.nova.client.module.impl.player;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.Items;
public final class MilkBucketSelectModule extends ContextualHotbarSelectModule {
 public MilkBucketSelectModule(){super("Milk Bucket Select","Selects milk when affected by common negative effects.",Items.MILK_BUCKET);}
 @Override protected boolean condition(MinecraftClient c){return c.player.hasStatusEffect(net.minecraft.entity.effect.StatusEffects.POISON) || c.player.hasStatusEffect(net.minecraft.entity.effect.StatusEffects.WITHER) || c.player.hasStatusEffect(net.minecraft.entity.effect.StatusEffects.SLOWNESS) || c.player.hasStatusEffect(net.minecraft.entity.effect.StatusEffects.WEAKNESS);}
}
