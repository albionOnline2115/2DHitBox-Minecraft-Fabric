package Pvp.twodhitbox.client;

import Pvp.twodhitbox.client.Commands;
import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

public class TwoDHitboxClient implements ClientModInitializer {

    // --- Zmienne sterujące (podpięte pod GUI) ---
    public static boolean onlyWithF3B = false;
    public static boolean fullBox = false;

    // NOWE: Zmienne kolorów RGB (Domyślnie biały)
    public static int red = 255;
    public static int green = 255;
    public static int blue = 255;

    public static final RenderLayer LEGIT_2D_BOX = RenderLayer.of(
            "legit_2d_box",
            VertexFormats.POSITION_COLOR,
            VertexFormat.DrawMode.QUADS,
            1536,
            RenderLayer.MultiPhaseParameters.builder()
                    .program(RenderPhase.POSITION_COLOR_PROGRAM)
                    .transparency(RenderPhase.TRANSLUCENT_TRANSPARENCY)
                    .depthTest(RenderPhase.LEQUAL_DEPTH_TEST)
                    .cull(RenderPhase.DISABLE_CULLING)
                    .build(false)
    );

    @Override
    public void onInitializeClient() {

        Pvp.twodhitbox.client.ConfigManager.load();

        // Rejestrujemy komendy
        Commands.register();

        WorldRenderEvents.LAST.register(context -> {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client.world == null || client.player == null) return;

            // --- FUNKCJA: Tylko z F3+B ---
            // Jeśli tryb jest ON, a F3+B jest wyłączone - kończymy renderowanie!
            if (onlyWithF3B && !client.getEntityRenderDispatcher().shouldRenderHitboxes()) {
                return;
            }

            MatrixStack matrices = context.matrixStack();
            VertexConsumerProvider.Immediate immediate = client.getBufferBuilders().getEntityVertexConsumers();
            VertexConsumer buffer = immediate.getBuffer(LEGIT_2D_BOX);

            Vec3d cameraPos = context.camera().getPos();
            float tickDelta = context.tickCounter().getTickDelta(true);

            for (PlayerEntity player : client.world.getPlayers()) {
                if (player == client.player || player.isInvisible()) continue;
                if (!context.frustum().isVisible(player.getBoundingBox())) continue;

                double x = MathHelper.lerp(tickDelta, player.prevX, player.getX());
                double y = MathHelper.lerp(tickDelta, player.prevY, player.getY());
                double z = MathHelper.lerp(tickDelta, player.prevZ, player.getZ());

                // Prawdziwy środek gracza w świecie gry
                double playerCenterY = y + player.getHeight() / 2.0;
                Vec3d centerPos = new Vec3d(x, playerCenterY, z);

                // --- 💎 NAPRAWA OFFSETU: Wektor w stronę kamery ---
                // Obliczamy idealną linię prostą od przeciwnika do Twoich oczu
                Vec3d toCamera = cameraPos.subtract(centerPos).normalize();

                // Wysuwamy hitbox o 0.4 kratki DOKŁADNIE wzdłuż tej linii!
                // Na ekranie monitora ramka zawsze będzie na idealnym środku,
                // a w grze 3D bezpiecznie wyjdzie przed brzuch skina.
                double renderX = centerPos.x + toCamera.x * 0.4;
                double renderY = centerPos.y + toCamera.y * 0.4;
                double renderZ = centerPos.z + toCamera.z * 0.4;

                float distance = (float) cameraPos.distanceTo(centerPos);
                float sizeMultiplier = Math.max(1.0f, distance / 6.0f);

                matrices.push();

                // Przesuwamy ramkę na naszą nową, idealnie wycentrowaną pozycję
                matrices.translate(renderX - cameraPos.x, renderY - cameraPos.y, renderZ - cameraPos.z);
                matrices.multiply(client.gameRenderer.getCamera().getRotation());

                float scale = 0.025f;
                matrices.scale(-scale, -scale, scale);

                // (USUNIĘTO błędną linijkę z -15.0f)

                Matrix4f matrix = matrices.peek().getPositionMatrix();

                // --- DYNAMICZNE SKALOWANIE (Trygonometria) ---
                float pitch = Math.abs(client.gameRenderer.getCamera().getPitch());
                float pitchRad = pitch * (float)Math.PI / 180f;

                float dynHeight = (float) (player.getHeight() * Math.cos(pitchRad) + player.getWidth() * Math.sin(pitchRad));
                float dynWidth = player.getWidth() * 1.3f;

                float rawHeight = dynHeight * 40f;
                float rawWidth = dynWidth * 40f;

                float pad = 4f * sizeMultiplier;

                float top = -(rawHeight / 2f) - pad;
                float bottom = (rawHeight / 2f) - 2.0f;
                float left = -(rawWidth / 2f) - pad;
                float right = (rawWidth / 2f) + pad;

                float width = right - left;
                float height = bottom - top;

                // Kolory z GUI
                float r = red / 255.0f;
                float g = green / 255.0f;
                float b = blue / 255.0f;
                float a = 1.0f;

                float t = 1.5f * sizeMultiplier;
                float len = width / 3.0f;

                if (fullBox) {
                    drawRect(buffer, matrix, left, top, width, t, r, g, b, a); // Góra
                    drawRect(buffer, matrix, left, bottom - t, width, t, r, g, b, a); // Dół
                    drawRect(buffer, matrix, left, top, t, height, r, g, b, a); // Lewa
                    drawRect(buffer, matrix, right - t, top, t, height, r, g, b, a); // Prawa
                } else {
                    drawCorners(buffer, matrix, left, top, right, bottom, len, t, r, g, b, a);
                }

                matrices.pop();
            }

            immediate.draw();
        });
    }

    private void drawRect(VertexConsumer buffer, Matrix4f matrix, float x, float y, float width, float height, float r, float g, float b, float a) {
        buffer.vertex(matrix, x, y + height, 0).color(r, g, b, a);
        buffer.vertex(matrix, x + width, y + height, 0).color(r, g, b, a);
        buffer.vertex(matrix, x + width, y, 0).color(r, g, b, a);
        buffer.vertex(matrix, x, y, 0).color(r, g, b, a);
    }

    private void drawCorners(VertexConsumer buffer, Matrix4f matrix, float left, float top, float right, float bottom, float len, float t, float r, float g, float b, float a) {
        drawRect(buffer, matrix, left, top, len, t, r, g, b, a);
        drawRect(buffer, matrix, left, top, t, len, r, g, b, a);
        drawRect(buffer, matrix, right - len, top, len, t, r, g, b, a);
        drawRect(buffer, matrix, right - t, top, t, len, r, g, b, a);
        drawRect(buffer, matrix, left, bottom - t, len, t, r, g, b, a);
        drawRect(buffer, matrix, left, bottom - len, t, len, r, g, b, a);
        drawRect(buffer, matrix, right - len, bottom - t, len, t, r, g, b, a);
        drawRect(buffer, matrix, right - t, bottom - len, t, len, r, g, b, a);
    }
}