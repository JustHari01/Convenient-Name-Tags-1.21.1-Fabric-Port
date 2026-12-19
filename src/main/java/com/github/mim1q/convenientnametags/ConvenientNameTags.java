/* Modified for the unofficial Minecraft 1.21.1 Fabric port. */
package com.github.mim1q.convenientnametags;

import com.github.mim1q.convenientnametags.config.ConvenientNameTagsConfig;
import com.github.mim1q.convenientnametags.network.RenameNameTagPacket;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceConditions;
import net.minecraft.util.Identifier;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ConvenientNameTags implements ModInitializer {
  public static final String MOD_ID = "convenientnametags";
  public static final Logger LOGGER = LogManager.getLogger();
  public static final ConvenientNameTagsConfig CONFIG = ConvenientNameTagsConfig.createAndLoad();

  @Override
  public void onInitialize() {
    LOGGER.info("Convenient Name Tags is initializing...");

    ResourceConditions.register(NameTagRecipeCondition.TYPE);
    PayloadTypeRegistry.playC2S().register(RenameNameTagPacket.ID, RenameNameTagPacket.CODEC);
    ServerPlayNetworking.registerGlobalReceiver(RenameNameTagPacket.ID, (payload, context) -> payload.apply(context.player()));
  }

  public static Identifier createId(String path) {
    return Identifier.of(MOD_ID, path);
  }
}
