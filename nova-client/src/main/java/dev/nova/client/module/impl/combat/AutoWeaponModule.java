package dev.nova.client.module.impl.combat;
import dev.nova.client.module.Category; import dev.nova.client.module.Module; import net.minecraft.client.MinecraftClient; import net.minecraft.entity.LivingEntity; import net.minecraft.entity.player.PlayerEntity; import net.minecraft.item.AxeItem; import net.minecraft.item.SwordItem; import net.minecraft.util.hit.EntityHitResult; import org.lwjgl.glfw.GLFW;
/** Selects an axe against a blocking player, otherwise the first sword in the hotbar. */
public final class AutoWeaponModule extends Module {
 public AutoWeaponModule(){super("Auto Weapon","Selects a sword for combat or an axe against a blocking player.",Category.COMBAT,GLFW.GLFW_KEY_UNKNOWN);}
 @Override public void onTick(){MinecraftClient c=MinecraftClient.getInstance();if(c.player==null||c.currentScreen!=null)return; boolean axe=c.crosshairTarget instanceof EntityHitResult h&&h.getEntity() instanceof PlayerEntity p&&p.isBlocking();int found=-1;
 for(int i=0;i<9;i++){var s=c.player.getInventory().getStack(i);if(axe?s.getItem() instanceof AxeItem:s.getItem() instanceof SwordItem){found=i;break;}}
 if(found>=0)c.player.getInventory().selectedSlot=found;}
}