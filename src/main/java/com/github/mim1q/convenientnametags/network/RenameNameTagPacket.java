/* Modified for the unofficial Minecraft 1.21.1 Fabric port. */
package com.github.mim1q.convenientnametags.network;

import com.github.mim1q.convenientnametags.ConvenientNameTags;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

public record RenameNameTagPacket(String customName) implements CustomPayload {
  public static final Id<RenameNameTagPacket> ID = new Id<>(ConvenientNameTags.createId("rename_name_tag"));
  public static final PacketCodec<RegistryByteBuf, RenameNameTagPacket> CODEC =
    PacketCodec.tuple(PacketCodecs.string(50), RenameNameTagPacket::customName, RenameNameTagPacket::new);
  @Override public Id<? extends CustomPayload> getId() { return ID; }
  public void apply(ServerPlayerEntity player) {
    var stack = player.getMainHandStack();
    if (stack.isEmpty() || !stack.isOf(net.minecraft.item.Items.NAME_TAG) || !ConvenientNameTags.CONFIG.enableRenameScreen()) return;
    if (ConvenientNameTags.CONFIG.denylist().stream().anyMatch(customName::contains)) {
      player.sendMessage(Text.translatable("message.convenientnametags.denylisted"));
      return;
    }
    int cost = Math.max(0, ConvenientNameTags.CONFIG.renameCost()) *
      (ConvenientNameTags.CONFIG.renameCostPerWholeStack() ? 1 : stack.getCount());
    if (customName.isEmpty()) stack.remove(DataComponentTypes.CUSTOM_NAME);
    else if (player.experienceLevel >= cost) {
      player.setExperienceLevel(player.experienceLevel - cost);
      stack.set(DataComponentTypes.CUSTOM_NAME, Text.literal(customName));
    }
  }
}
