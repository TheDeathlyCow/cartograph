package com.miir.cartograph.client.gui.components;

import com.miir.cartograph.Cartograph;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import org.joml.Vector2d;
import org.joml.Vector2i;

public class PaintableViewportComponent extends AbstractWidget {
    protected static final int DEFAULT_X = 256;
    protected static final int DEFAULT_Y = 256;

    protected static final int DEFAULT_WIDTH = 100;
    protected static final int DEFAULT_HEIGHT = 100;


    private final Minecraft minecraft;
    private int textureWidth, textureHeight;

    private Vector2d center;
    private int zoom = 1;
    private NativeImage image;
    private DynamicTexture painting;
    private Tool currentTool = Tool.BRUSH;
    private int brushSize = 1;

    public int currentColor = 0xFFFF0000;


    protected static final Identifier TEX_ID = Cartograph.id("painting");

    public PaintableViewportComponent(Minecraft minecraft) {
        this(minecraft, 0, 0, DEFAULT_WIDTH, DEFAULT_HEIGHT);
    }

    public PaintableViewportComponent(Minecraft minecraft, int x, int y, int width, int height) {
        super(x, y, width, height, Component.empty());
        this.minecraft = minecraft;
        this.center = new Vector2d(0, 0);
        this.image = new NativeImage(NativeImage.Format.RGBA, DEFAULT_X, DEFAULT_Y, false);
        this.image.fillRect(0, 0, DEFAULT_X, DEFAULT_Y, 0x8800FFFF);
        this.textureHeight = DEFAULT_Y;
        this.textureWidth = DEFAULT_X;
        this.painting = new DynamicTexture(TEX_ID::toString, this.image);
        this.minecraft.getTextureManager().register(TEX_ID, this.painting);
    }

    public void update() {
    }

    private Vector2i toImageCoords(double x, double y) {
        return this.toImageCoords(new Vector2d(x, y));
    }

    private Vector2i toImageCoords(Vector2d componentCoords) {
        Vector2d offsetPos = componentCoords.sub(this.center).sub(this.getX(), this.getY());
        Vector2i rounded = new Vector2i(Mth.floor(offsetPos.x), Mth.floor(offsetPos.y));
        return rounded.mul(this.painting.getPixels().getWidth() / this.width);
    }


    @Override
    public void onClick(MouseButtonEvent event, boolean doubleClick) {
        if (!event.hasShiftDown()) {
            Vector2i px = this.toImageCoords(event.x(), event.y());
            this.paint(px);
        }

    }


//    private void maskBrush(Vector2i center) {
//
//    }

    private void paint(Vector2i px) {
        if (px.x < 0 || px.x > DEFAULT_X || px.y < 0 || px.y > DEFAULT_Y) {
            return;
        }
        switch (this.currentTool) {
            case BRUSH -> {
                this.painting.getPixels().setPixel(px.x, px.y, this.currentColor);
                break;
            }
            case ERASER -> {
                this.painting.getPixels().setPixel(px.x, px.y, 0x00_00_00_00);
                break;
            }
        }
        this.painting.upload();

    }

//    @Override
//    public void onRelease(MouseButtonEvent event) {
//        this.painting.upload();
//    }

    @Override
    protected void onDrag(MouseButtonEvent event, double dx, double dy) {
        if (event.hasShiftDown()) {
            this.center.add(dx * this.zoom, dy * this.zoom);
        } else {
            Vector2i px = this.toImageCoords(event.x(), event.y());
            this.paint(px);
        }
    }
    public int setBrushSize(int size) {
        this.brushSize = size;
        return this.brushSize;
    }
    public int getBrushSize() {
        return this.brushSize;
    }
    public Tool setCurrentTool(Tool tool) {
        this.currentTool = tool;
        return tool;
    }

    public Tool getCurrentTool() {
        return this.currentTool;
    }

    public int getZoom() {
        return this.zoom;
    }
    public int setZoom(int zoom) {
        this.zoom = zoom;
        return this.zoom;
    }

    @Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
        graphics.blit(
        RenderPipelines.GUI_TEXTURED, TEX_ID, Mth.ceil(this.getX() + center.x), Mth.ceil(this.getY() + center.y), 0.0F, 0.0F, this.getWidth(), this.getHeight(), this.textureWidth, this.textureHeight
        );
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {

    }
    public enum Tool {
        ERASER,
        BRUSH,
        PAN
    }
}
