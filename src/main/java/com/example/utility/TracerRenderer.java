package com.example.utility;

import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.ShaderProgramKeys;
import net.minecraft.client.render.*;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

public final class TracerRenderer {
    private TracerRenderer() {}

    public static void render(WorldRenderContext ctx) {
        if (!Modules.tracers) return;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.world == null || mc.player == null) return;

        Camera camera = ctx.camera();
        Vec3d camPos = camera.getPos();
        float tickDelta = ctx.tickCounter().getTickDelta(true);
        Matrix4f matrix = ctx.matrixStack().peek().getPositionMatrix();

        // punkt startowy: tuż przed kamerą (środek ekranu)
        Vec3d start = Vec3d.fromPolar(camera.getPitch(), camera.getYaw()).multiply(0.5);

        RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);
        RenderSystem.disableDepthTest();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.lineWidth(1.5f);

        BufferBuilder buf = Tessellator.getInstance()
                .begin(VertexFormat.DrawMode.DEBUG_LINES, VertexFormats.POSITION_COLOR);

        boolean any = false;
        for (Entity e : mc.world.getEntities()) {
            if (!(e instanceof PlayerEntity p) || p == mc.player || p.isSpectator()) continue;

            Vec3d target = p.getLerpedPos(tickDelta)
                    .add(0, p.getHeight() / 2.0, 0)
                    .subtract(camPos);

            // kolor zależny od dystansu: blisko = czerwony, daleko = zielony
            float dist = (float) Math.min(mc.player.distanceTo(p) / 64f, 1f);
            float r = 1f - dist, g = dist, b = 0.2f;

            buf.vertex(matrix, (float) start.x, (float) start.y, (float) start.z).color(r, g, b, 1f);
            buf.vertex(matrix, (float) target.x, (float) target.y, (float) target.z).color(r, g, b, 1f);
            any = true;
        }

        if (any) BufferRenderer.drawWithGlobalProgram(buf.end());

        RenderSystem.lineWidth(1f);
        RenderSystem.disableBlend();
        RenderSystem.enableDepthTest();
    }
}
