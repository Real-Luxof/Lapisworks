package com.luxof.lapisworks.client.screens;

import at.petrak.hexcasting.api.casting.eval.ExecutionClientView;
import at.petrak.hexcasting.api.casting.eval.ResolvedPatternType;
import at.petrak.hexcasting.api.casting.math.HexPattern;
import at.petrak.hexcasting.client.gui.GuiSpellcasting;
import at.petrak.hexcasting.common.lib.hex.HexEvalSounds;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.sound.SoundManager;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.List;

import static com.luxof.lapisworks.Lapisworks.id;
import static com.luxof.lapisworks.LapisworksIDs.SET_PATTERNS_ON_CHALK;

public class ChalkWithPatternScreen extends HandledScreen<ChalkWithPatternScreenHandler> {
    private static final Identifier TEXTURE = id("textures/gui/chalk_with_pattern.png");
    private final GuiSpellcasting guiSpellcasting;

    private int minX;
    private int maxX;
    private int minY;
    private int maxY;

    private final List<HexPattern> patterns = new ArrayList<>();

    public final int patternLimit = 5;
    public ChalkWithPatternScreen(
        ChalkWithPatternScreenHandler handler,
        PlayerInventory inventory,
        Text title
    ) {
        super(handler, inventory, title);
        backgroundWidth = 256;
        backgroundHeight = 256;
        guiSpellcasting = new GuiSpellcasting(
                Hand.MAIN_HAND, new ArrayList<>(), new ArrayList<>(), null, 0
        );
    }

    @Override
    protected void drawBackground(DrawContext context, float delta, int mouseX, int mouseY) {
        context.enableScissor(minX, minY, maxX, maxY);
        guiSpellcasting.render(context, mouseX, mouseY, delta);
        context.disableScissor();
        context.drawTexture(TEXTURE, x, y, 0, 0, backgroundWidth, backgroundHeight);
    }

    @Override
    protected void drawForeground(DrawContext context, int mouseX, int mouseY) {

    }

    @Override
    public void mouseMoved(double mouseX, double mouseY) {
        if (isInStaffGrid(mouseX, mouseY)) guiSpellcasting.mouseMoved(mouseX, mouseY);
        super.mouseMoved(mouseX, mouseY);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (isInStaffGrid(mouseX, mouseY) && patterns.size() < patternLimit)
            guiSpellcasting.mouseClicked(mouseX, mouseY, button);
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (isInStaffGrid(mouseX, mouseY)) guiSpellcasting.mouseReleased(mouseX, mouseY, button);
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (isInStaffGrid(mouseX, mouseY)) guiSpellcasting.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }

    @Override
    public void close() {

        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeBlockPos(handler.getBlockPos());
        buf.writeInt(patterns.size());

        for (HexPattern pattern : patterns)
            buf.writeNbt(pattern.serializeToNBT());

        ClientPlayNetworking.send(
                SET_PATTERNS_ON_CHALK,
                buf
        );

        super.close();

    }

    private boolean isInStaffGrid(double mouseX, double mouseY) {
        return minX <= mouseX && mouseX <= maxX && minY <= mouseY && mouseY <= maxY;
    }

    private void addPattern(HexPattern pattern, int idx) {
        if (patterns.size() >= patternLimit) {
            guiSpellcasting.recvServerUpdate(
                    new ExecutionClientView(
                            false,
                            ResolvedPatternType.ERRORED,
                            new ArrayList<>(),
                            new NbtCompound()
                    ),
                    idx
            );
            return;
        }
        patterns.add(pattern);
        guiSpellcasting.recvServerUpdate(
                new ExecutionClientView(
                        false,
                        ResolvedPatternType.EVALUATED,
                        new ArrayList<>(),
                        new NbtCompound()
                ),
                idx
        );
    }

    @Override
    protected void init() {
        super.init();
        if (client == null) return;
        guiSpellcasting.init(client, width, height);
        // gulp
        ((GuiSpellcastingInterface) (Object) guiSpellcasting).lapisworks$SetOnPatternDrawn(this::addPattern);

        minX = x + 16;
        maxX = x + 240;
        minY = y + 16;
        maxY = y + 240;
    }
}
