package dev.nova.client.module.impl.combat;
import dev.nova.client.module.Category;
import dev.nova.client.module.Module;
import dev.nova.client.setting.NumberSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.EntityHitResult;
import org.lwjgl.glfw.GLFW;
/** Attacks the living entity already under the vanilla crosshair when attack cooldown is ready. */
public final class TriggerbotModule extends Module {
 private final NumberSetting range=addSetting(new NumberSetting("Range","Maximum target distance.",4.0,1.0,6.0,0.5));
 public TriggerbotModule(){super("Triggerbot","Automatically attacks a visible living crosshair target.",Category.COMBAT,GLFW.GLFW_KEY_UNKNOWN);}
 @Override public void onTick(){MinecraftClient c=MinecraftClient.getInstance(); if(c.player==null||c.world==null||c.interactionManager==null||c.currentScreen!=null||!(c.crosshairTarget instanceof EntityHitResult h))return;
 if(h.getEntity() instanceof LivingEntity e && e!=c.player && e.isAlive() && c.player.canSee(e) && c.player.distanceTo(e)<=range.get() && c.player.getAttackCooldownProgress(0.5f)>=1.0f){c.interactionManager.attackEntity(c.player,e);c.player.swingHand(Hand.MAIN_HAND);}}
}