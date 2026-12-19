/* Modified for the unofficial Minecraft 1.21.1 Fabric port. */
package com.github.mim1q.convenientnametags;

import com.mojang.serialization.MapCodec;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceCondition;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceConditionType;
import net.minecraft.registry.RegistryWrapper;

public record NameTagRecipeCondition() implements ResourceCondition {
  public static final ResourceConditionType<NameTagRecipeCondition> TYPE =
    ResourceConditionType.create(ConvenientNameTags.createId("name_tag_recipe_enabled"), MapCodec.unit(new NameTagRecipeCondition()));
  @Override public ResourceConditionType<?> getType() { return TYPE; }
  @Override public boolean test(RegistryWrapper.WrapperLookup lookup) { return ConvenientNameTags.CONFIG.enableCraftingRecipe(); }
}
