package dev.nova.client.module.impl.player;
import dev.nova.client.module.Category; import dev.nova.client.module.Module; import net.minecraft.client.MinecraftClient; import net.minecraft.item.ArmorItem; import net.minecraft.registry.Registries; import net.minecraft.entity.EquipmentSlot; import net.minecraft.screen.slot.SlotActionType; import org.lwjgl.glfw.GLFW;
/** Quick-moves wearable armour from the main inventory when its matching armour slot is empty. */
public final class AutoArmorModule extends Module {
 public AutoArmorModule(){super("Auto Armor","Equips armour into empty armour slots from your inventory.",Category.PLAYER,GLFW.GLFW_KEY_UNKNOWN);}
 @Override public void onTick(){MinecraftClient c=MinecraftClient.getInstance();if(c.player==null||c.interactionManager==null||c.currentScreen!=null)return;
 for(int i=9;i<36;i++){var stack=c.player.getInventory().getStack(i);if(!(stack.getItem() instanceof ArmorItem))continue;
 String path=Registries.ITEM.getId(stack.getItem()).getPath();
 EquipmentSlot slot=path.endsWith("helmet")||path.endsWith("_cap")?EquipmentSlot.HEAD:path.endsWith("chestplate")||path.equals("elytra")?EquipmentSlot.CHEST:path.endsWith("leggings")?EquipmentSlot.LEGS:path.endsWith("boots")?EquipmentSlot.FEET:null;
 if(slot!=null&&c.player.getEquippedStack(slot).isEmpty()){c.interactionManager.clickSlot(c.player.playerScreenHandler.syncId,i,0,SlotActionType.QUICK_MOVE,c.player);return;}}}
}