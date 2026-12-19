/* Modified for the unofficial Minecraft 1.21.1 Fabric port. */
package com.github.mim1q.convenientnametags.screen;

import com.github.mim1q.convenientnametags.ConvenientNameTags;
import com.github.mim1q.convenientnametags.network.RenameNameTagPacket;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.tooltip.Tooltip;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

@Environment(EnvType.CLIENT)
public class RenameNameTagScreen extends Screen {
  private final ClientPlayerEntity player;
  private final ItemStack stack;
  private TextFieldWidget field;
  private ButtonWidget apply, clear;

  public RenameNameTagScreen(ClientPlayerEntity player, ItemStack stack) {
    super(Text.translatable("gui.convenientnametags.title"));
    this.player = player;
    this.stack = stack;
  }

  private int cost() {
    return Math.max(0, ConvenientNameTags.CONFIG.renameCost()) *
      (ConvenientNameTags.CONFIG.renameCostPerWholeStack() ? 1 : stack.getCount());
  }

  @Override protected void init() {
    int x = width / 2, y = height / 2;
    field = new TextFieldWidget(textRenderer, x - 100, y - 10, 200, 20, Text.empty());
    field.setMaxLength(50);
    if (stack.contains(net.minecraft.component.DataComponentTypes.CUSTOM_NAME)) field.setText(stack.getName().getString());
    addDrawableChild(field);
    apply = button(x-101, y+14, "apply", () -> send(field.getText()));
    clear = button(x-79, y+14, "clear", () -> send(""));
    button(x-57, y+14, "cancel", this::close);
    clear.active = stack.contains(net.minecraft.component.DataComponentTypes.CUSTOM_NAME);
    field.setChangedListener(value -> updateApply());
    updateApply();
    setInitialFocus(field);
  }

  private ButtonWidget button(int x, int y, String key, Runnable action) {
    return addDrawableChild(ButtonWidget.builder(Text.translatable("gui.convenientnametags."+key), b -> action.run())
      .dimensions(x,y,20,20)
      .tooltip(Tooltip.of(Text.translatable("gui.convenientnametags."+key+".tooltip")))
      .build());
  }

  private void updateApply() {
    String current = stack.contains(net.minecraft.component.DataComponentTypes.CUSTOM_NAME) ? stack.getName().getString() : "";
    apply.active = !field.getText().isBlank() && !field.getText().equals(current) && player.experienceLevel >= cost();
    if (!apply.active && player.experienceLevel < cost())
      apply.setTooltip(Tooltip.of(Text.translatable("gui.convenientnametags.not_enough_experience").formatted(Formatting.RED)));
    else apply.setTooltip(Tooltip.of(Text.translatable("gui.convenientnametags.apply.tooltip")));
  }

  private void send(String name) {
    ClientPlayNetworking.send(new RenameNameTagPacket(name));
    close();
  }

  @Override public boolean keyPressed(int key, int scan, int modifiers) {
    if (key == 257) {
      if ((modifiers & 1) != 0 && clear.active) { clear.onPress(); return true; }
      if (apply.active) { apply.onPress(); return true; }
    }
    return super.keyPressed(key, scan, modifiers);
  }

  @Override public void render(DrawContext context, int mouseX, int mouseY, float delta) {
    renderBackground(context, mouseX, mouseY, delta);
    int x = width/2, y = height/2;
    context.drawTextWithShadow(textRenderer, getTitle(), x-100, y-22, 0xffffff);
    if (cost() > 0) {
      Text text = Text.translatable("gui.convenientnametags.experience_required",cost())
        .formatted(player.experienceLevel >= cost() ? Formatting.GREEN : Formatting.RED);
      int w = textRenderer.getWidth(text);
      context.fill(x+97-w,y-24,x+101,y-13,0x80000000);
      context.drawTextWithShadow(textRenderer,text,x+99-w,y-22,0xffffff);
    }
    super.render(context,mouseX,mouseY,delta);
  }

  @Override public boolean shouldPause() { return false; }
  public static void open(PlayerEntity player, ItemStack stack) {
    MinecraftClient.getInstance().setScreen(new RenameNameTagScreen((ClientPlayerEntity) player, stack));
  }
}
