package dev.nova.client.module.impl.combat;
import dev.nova.client.module.Category;
import dev.nova.client.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.util.hit.EntityHitResult;
import org.lwjgl.glfw.GLFW;
/** Selects a mace against an armoured player; attacking remains manual. */
public final class BreachWeaponSelectModule extends Module {
 public BreachWeaponSelectModule(){super("Breach Weapon Select","Selects a mace against an armoured player.",Category.COMBAT,GLFW.GLFW_KEY_UNKNOWN);}
 @Override public void onTick(){
  MinecraftClient c=MinecraftClient.getInstance();
  if(c.player==null||c.currentScreen!=null||!(c.crosshairTarget instanceof EntityHitResult hit)||!(hit.getEntity() instanceof PlayerEntity target))return;
  for(var stack:target.getArmorItems())if(!stack.isEmpty()){
   for(int i=0;i<9;i++)if(c.player.getInventory().getStack(i).isOf(Items.MACE)){c.player.getInventory().selectedSlot=i;return;}
   return;
  }
 }
}