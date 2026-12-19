/* Modified for the unofficial Minecraft 1.21.1 Fabric port. */
package com.github.mim1q.convenientnametags.mixin.client;
import com.github.mim1q.convenientnametags.ConvenientNameTags;
import com.github.mim1q.convenientnametags.screen.RenameNameTagScreen;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.NameTagItem;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
@Mixin(NameTagItem.class)
public abstract class NameTagUseMixin extends Item {
  public NameTagUseMixin(Settings settings) { super(settings); }
  @Override
  public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
    ItemStack itemStack = user.getStackInHand(hand);
    if (hand == Hand.OFF_HAND) {
      return TypedActionResult.pass(itemStack);
    }
    if (world.isClient() && ConvenientNameTags.CONFIG.enableRenameScreen()) {
      RenameNameTagScreen.open(user, itemStack);
    }
    return ConvenientNameTags.CONFIG.enableRenameScreen() ? TypedActionResult.success(itemStack) : TypedActionResult.pass(itemStack);
  }

}
