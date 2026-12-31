package com.teamtea.eclipticseasons.client.gui.screen.widget;

import lombok.Setter;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ARGB;
import org.jspecify.annotations.NonNull;

public class WoodenButtonWidget extends Button.Plain {
    @Setter
    private boolean select;
    @Setter
    private WidgetSprites overrideSprites;

    // public WoodenButtonWidget(Builder builder) {
    //     super(builder);
    // }

    protected WoodenButtonWidget(int x, int y, int width, int height, Component message, OnPress onPress, CreateNarration createNarration) {
        super(x, y, width, height, message, onPress, createNarration);
    }

    public static WoodenButtonWidget simple(int width, Component message, OnPress onPress) {
        return new WoodenButtonWidget(0, 0, width, 20, message, onPress, Button.DEFAULT_NARRATION);
    }

    @Override
    protected void extractContents(GuiGraphicsExtractor graphics) {
        super.extractContents(graphics);
        WidgetSprites clientSprites = overrideSprites != null ? overrideSprites : SpritesConstant.getClientSprites();
        graphics.blitSprite(GuiPipeline.TEXTURED,clientSprites.get(this.active, this.isHovered() || this.isFocused() || this.select), this.getX(), this.getY(), this.getWidth(), this.getHeight(), ARGB.white(this.alpha));
        this.extractDefaultLabel(graphics.textRendererForWidget(this, GuiGraphicsExtractor.HoveredTextEffects.NONE));
    }
}
//     @Override
//     protected void extractContents(GuiGraphicsExtractor graphics) {
//         this.extractDefaultSprite(graphics);
//         this.extractDefaultLabel(graphics.textRendererForWidget(this, GuiGraphicsExtractor.HoveredTextEffects.NONE));
//     }
// }
