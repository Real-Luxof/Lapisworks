package com.luxof.lapisworks.client.screens;

import at.petrak.hexcasting.api.casting.math.HexPattern;

import java.util.function.BiConsumer;

public interface GuiSpellcastingInterface {
    void lapisworks$SetOnPatternDrawn(BiConsumer<HexPattern, Integer> onPatternDrawn);
}
